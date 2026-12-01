package com.lmda.app.service;

import com.lmda.app.common.dto.PollDataDto;
import com.lmda.app.common.dto.PushDataDto;
import com.lmda.app.constants.Provider;
import com.lmda.app.dto.*;
import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import com.lmda.app.model.*;
import com.lmda.app.repository.CommentaryRepository;
import com.lmda.app.repository.MatchRepository;
import com.lmda.app.repository.ProviderMatchMapRepository;
import com.lmda.app.repository.ProviderSnapshotRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class MatchService {
  private MatchRepository matchRepository;
  private ProviderMatchMapRepository providerMatchMapRepository;
  private ProviderSnapshotRepository providerSnapshotRepository;
  private CommentaryRepository commentaryRepository;

  public List<MatchDataLite> getMatchDataLite(Provider provider) {
    List<Match> matches = matchRepository.findAll();
    return matches.stream()
        .map(match -> MatchDataLite.from(match, getSnapshot(match, provider)).build())
        .collect(Collectors.toList());
  }

  public MatchData getMatchData(Long matchId, Provider provider) {
    Match match = getMatchByIdOrElseThrowException(matchId);
    ProviderSnapshot providerSnapshot = getSnapshot(match, provider);
    return MatchData.from(match, providerSnapshot).build();
  }

  public ScoreData getScoreData(Long matchId, Provider provider) {
    Match match = getMatchByIdOrElseThrowException(matchId);
    ProviderSnapshot providerSnapshot = getSnapshot(match, provider);
    return ScoreData.fromProviderSnapshot(matchId, providerSnapshot).build();
  }

  public CommentaryDetails getMatchCommentary(
      Long matchId, Integer limit, Sort.Direction direction, Provider provider) {
    Match match = getMatchByIdOrElseThrowException(matchId);
    List<Commentary> commentaries;

    CommentaryDetails.CommentaryDetailsBuilder commentaryDetailsBuilder =
        CommentaryDetails.builder().matchId(matchId);

    if (provider == null) {
      // same provider as the score: primary, falling back to secondary
      String providerName = getServedProvider(match);
      commentaries =
          commentaryRepository.getCommentaries(
              matchId, providerName, limit, null != direction ? direction.name() : "ASC");
      commentaryDetailsBuilder.source(providerName);
    } else {
      commentaries =
          commentaryRepository.getCommentaries(
              matchId, provider.getName(), limit, null != direction ? direction.name() : "ASC");
      commentaryDetailsBuilder.source(provider.getName());
    }

    if (!commentaries.isEmpty()) {
      commentaryDetailsBuilder.items(
          commentaries.stream().map(CommentaryDetails.CommentaryItem::fromCommentary).toList());
    }

    return commentaryDetailsBuilder.build();
  }

  public List<ProviderMatchMap> findAllByMatchIdAndId_Provider(
      List<Long> matchIds, Provider provider) {
    return providerMatchMapRepository.findAllByMatchIdInAndId_Provider(
        matchIds, provider.getName());
  }

  public void save(Match match) {
    matchRepository.save(match);
  }

  public Match resolveMatchByPushProvider(PushDataDto dto) {
    return resolveMatchIdByProvider(
        dto.getProvider(), dto.getProviderMatchId(), dto.getTeam1(), dto.getTeam2());
  }

  public Match resolveMatchByPollProvider(PollDataDto dto) {
    return resolveMatchIdByProvider(
        dto.getProvider(), dto.getProviderMatchId(), dto.getTeam1(), dto.getTeam2());
  }

  private Match resolveMatchIdByProvider(
      String providerName, String providerMatchId, String team1, String team2) {
    Provider provider = Provider.getByName(providerName);

    Optional<ProviderMatchMap> providerMatchMapOptional =
        getProviderMatchMap(provider, providerMatchId);

    AtomicReference<Match> matchAtomic = new AtomicReference<>();

    ProviderMatchMap matchMap =
        providerMatchMapOptional.orElseGet(
            () -> {
              matchAtomic.set(getOrCreateMatch(team1, team2));
              return mapDataProviderToMatch(matchAtomic.get(), provider, providerMatchId);
            });

    if (Objects.isNull(matchAtomic.get())) {
      matchAtomic.set(getMatchById(matchMap.getMatchId()));
    }

    return matchAtomic.get();
  }

  private Optional<ProviderMatchMap> getProviderMatchMap(
      @NotBlank Provider provider, @NotBlank String providerMatchId) {
    return providerMatchMapRepository.findById(
        new ProviderMatchMapId(provider.getName(), providerMatchId));
  }

  private ProviderMatchMap mapDataProviderToMatch(
      @NotNull Match match, @NotBlank Provider provider, @NotBlank String providerMatchId) {
    return providerMatchMapRepository.save(
        new ProviderMatchMap(
            new ProviderMatchMapId(provider.getName(), providerMatchId), match.getId()));
  }

  public Match getMatchById(Long matchId) {
    return matchRepository
        .findById(matchId)
        .orElseThrow(
            () ->
                new RuntimeException(
                    String.format("Unknow match id %s used to fetch the match", matchId)));
  }

  private Match getOrCreateMatch(@NotBlank String team1, @NotBlank String team2) {
    String matchName = generateMatchName(team1, team2);
    // name is unique, so look it up whatever the status is (scheduled, innings break...)
    return matchRepository.findByName(matchName).orElseGet(() -> createMatch(matchName));
  }

  private Match createMatch(String matchName) {
    // DB decides the winner if two requests create the same match together, so no lock needed
    int created =
        matchRepository.insertIfAbsent(
            matchName,
            MatchStatus.SCHEDULED.name(),
            Provider.getPrimaryProvider().orElse(Provider.getSecondaryProvider()).getName());
    if (created == 0) {
      log.info("Match {} was created by another request, reusing it", matchName);
    }
    return matchRepository.findByName(matchName).orElseThrow();
  }

  private String generateMatchName(String team1, String team2) {
    return team1 + " Vs " + team2 + " " + Instant.now().atZone(ZoneId.systemDefault()).getYear();
  }

  private ProviderSnapshot getSnapshot(Match match, Provider provider) {
    return null == provider
        ? getPrimarySnapshot(match).or(() -> getSecondarySnapshot(match)).orElse(null)
        : getSnapshotByProvider(match, provider).orElse(null);
  }

  public String getServedProvider(Match match) {
    return getPrimarySnapshot(match).isPresent()
        ? match.getPrimaryProvider()
        : Provider.getSecondaryProvider().getName();
  }

  public List<Match> getActiveMatches() {
    return matchRepository.findAllByStatusIn(
        List.of(MatchStatus.SCHEDULED, MatchStatus.LIVE, MatchStatus.INNINGS_BREAK));
  }

  private Optional<ProviderSnapshot> getPrimarySnapshot(Match match) {
    return getSnapshotByProvider(match, Provider.getByName(match.getPrimaryProvider()));
  }

  private Optional<ProviderSnapshot> getSecondarySnapshot(Match match) {
    return getSnapshotByProvider(match, Provider.getSecondaryProvider());
  }

  private Optional<ProviderSnapshot> getSnapshotByProvider(Match match, Provider provider) {
    return providerSnapshotRepository.findById(new SnapshotId(match.getId(), provider.getName()));
  }

  private Match getMatchByIdOrElseThrowException(Long matchId) {
    return matchRepository
        .findById(matchId)
        .orElseThrow(() -> new RuntimeException(String.format("No Match found by %s id", matchId)));
  }
}
