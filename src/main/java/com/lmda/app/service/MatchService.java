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

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class MatchService {
  private MatchRepository matchRepository;
  private ProviderMatchMapRepository providerMatchMapRepository;
  private ProviderSnapshotRepository providerSnapshotRepository;
  private CommentaryRepository commentaryRepository;

  public List<MatchDataLite> getMatchDataLite() {
    List<Match> matches = matchRepository.findAllByStatus(MatchStatus.LIVE);

    List<MatchDataLite> matchDataLites = new ArrayList<>();

    for (Match match : matches) {
      Optional<ProviderSnapshot> providerSnapshotOpt =
          providerSnapshotRepository.findById(
              SnapshotId.builder()
                  .provider(match.getPrimaryProvider())
                  .matchId(match.getId())
                  .build());

      if (providerSnapshotOpt.isEmpty()) {
        continue;
      }

      ProviderSnapshot providerSnapshot = providerSnapshotOpt.get();
      matchDataLites.add(
          MatchDataLite.builder()
              .id(match.getId())
              .name(match.getName())
              .source(match.getPrimaryProvider())
              .status(match.getStatus().name())
              .scoreDataLite(
                  ScoreDataLite.builder()
                      .runs(providerSnapshot.getRuns())
                      .overs(providerSnapshot.getOvers())
                      .innings(providerSnapshot.getInnings())
                      .wickets(providerSnapshot.getWickets())
                      .build())
              .build());
    }
    return matchDataLites;
  }

  public MatchData getMatchData(Long matchId) {

    Optional<Match> matchOpt = matchRepository.findById(matchId);
    if (matchOpt.isEmpty()) {
      throw new RuntimeException(String.format("No Match found by %s id", matchId));
    }

    List<ProviderMatchMap> providerMatchMaps = providerMatchMapRepository.findByMatchId(matchId);
    Map<String, String> providerIdMap = new HashMap<>();
    if (null != providerMatchMaps) {
      for (ProviderMatchMap providerMap : providerMatchMaps) {
        providerIdMap.put(
            providerMap.getId().getProvider(), providerMap.getId().getProviderMatchId());
      }
    }

    MatchData.MatchDataBuilder matchData =
        MatchData.builder()
            .id(matchOpt.get().getId())
            .name(matchOpt.get().getName())
            .source(matchOpt.get().getPrimaryProvider())
            .status(matchOpt.get().getStatus().name());

    Optional<ProviderSnapshot> providerSnapshotOpt =
        providerSnapshotRepository.findById(
            SnapshotId.builder()
                .provider(matchOpt.get().getPrimaryProvider())
                .matchId(matchOpt.get().getId())
                .build());

    providerSnapshotOpt.ifPresent(
        providerSnapshot ->
            matchData.scoreDataLite(
                ScoreDataLite.builder()
                    .runs(providerSnapshot.getRuns())
                    .overs(providerSnapshot.getOvers())
                    .innings(providerSnapshot.getInnings())
                    .wickets(providerSnapshot.getWickets())
                    .build()));

    matchData.providers(providerIdMap);

    return matchData.build();
  }

  public ScoreData getScoreData(Long matchId) {

    Optional<Match> matchOpt = matchRepository.findById(matchId);
    if (matchOpt.isEmpty()) {
      throw new RuntimeException(String.format("No Match found by %s id", matchId));
    }

    List<ProviderMatchMap> providerMatchMaps = providerMatchMapRepository.findByMatchId(matchId);
    Map<String, String> providerIdMap = new HashMap<>();
    if (null != providerMatchMaps) {
      for (ProviderMatchMap providerMap : providerMatchMaps) {
        providerIdMap.put(
            providerMap.getId().getProvider(), providerMap.getId().getProviderMatchId());
      }
    }

    ScoreData.ScoreDataBuilder scoreDataBuilder = ScoreData.builder().matchId(matchId);

    Optional<ProviderSnapshot> providerSnapshotOpt =
        providerSnapshotRepository.findById(
            SnapshotId.builder()
                .provider(matchOpt.get().getPrimaryProvider())
                .matchId(matchId)
                .build());

    providerSnapshotOpt.ifPresent(
        providerSnapshot ->
            scoreDataBuilder
                .status(matchOpt.get().getStatus().name())
                .innings(providerSnapshot.getInnings())
                .runs(providerSnapshot.getRuns())
                .overs(providerSnapshot.getOvers())
                .innings(providerSnapshot.getInnings())
                .wickets(providerSnapshot.getWickets())
                .source("")
                .updatedAt(providerSnapshot.getReceivedAt()));

    //    Optional<ProviderSnapshot> providerSnapshotOpt =
    //        providerSnapshotRepository.findById(
    //            SnapshotId.builder()
    //                .provider(matchOpt.get().getPrimaryProvider())
    //                .matchId(matchOpt.get().getId())
    //                .build());

    return scoreDataBuilder.build();
  }

  public @Nullable CommentaryDetails getMatchCommentary(Long matchId) {

    Optional<Match> matchOpt = matchRepository.findById(matchId);
    if (matchOpt.isEmpty()) {
      throw new RuntimeException(String.format("No Match found by %s id", matchId));
    }

    List<ProviderMatchMap> providerMatchMaps = providerMatchMapRepository.findByMatchId(matchId);
    Map<String, String> providerIdMap = new HashMap<>();
    if (null != providerMatchMaps) {
      for (ProviderMatchMap providerMap : providerMatchMaps) {
        providerIdMap.put(
            providerMap.getId().getProvider(), providerMap.getId().getProviderMatchId());
      }
    }

    CommentaryDetails.CommentaryDetailsBuilder commentaryDetailsBuilder =
        CommentaryDetails.builder().matchId(matchId).source("");

    List<Commentary> commentaries =
        commentaryRepository.findAllById_MatchIdAndId_ProviderOrderBySequenceDesc(
            matchOpt.get().getId(), matchOpt.get().getPrimaryProvider());

    if (!commentaries.isEmpty()) {

      commentaryDetailsBuilder.items(
          commentaries.stream()
              .map(
                  commentary ->
                      CommentaryDetails.CommentaryItem.builder()
                          .ballId(commentary.getId().getBallId())
                          .ball(commentary.getBallNo())
                          .over(commentary.getOverNo())
                          .innings(commentary.getInnings())
                          .text(commentary.getText())
                          .occurredAt(commentary.getOccurredAt())
                          .revision(commentary.getRevision())
                          .sequence(commentary.getSequence())
                          .build())
              .toList());
    }
    //    Optional<ProviderSnapshot> providerSnapshotOpt =
    //        providerSnapshotRepository.findById(
    //            SnapshotId.builder()
    //                .provider(matchOpt.get().getPrimaryProvider())
    //                .matchId(matchOpt.get().getId())
    //                .build());

    return commentaryDetailsBuilder.build();
  }

  public List<Match> getMatchByStatus(MatchStatus status) {
    return matchRepository.findAllByStatus(status);
  }

  public List<ProviderMatchMap> findAllByMatchId(List<Long> matchIds) {
    return providerMatchMapRepository.findByMatchIdIn(matchIds);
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
        new ProviderMatchMapId(provider.name(), providerMatchId));
  }

  private ProviderMatchMap mapDataProviderToMatch(
      @NotNull Match match, @NotBlank Provider provider, @NotBlank String providerMatchId) {
    return providerMatchMapRepository.save(
        new ProviderMatchMap(
            new ProviderMatchMapId(provider.name(), providerMatchId), match.getId()));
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
    return matchRepository
        .findByNameAndStatus(matchName, MatchStatus.LIVE)
        .orElse(createMatch(team1, team2));
  }

  private Match createMatch(String team1, String team2) {
    return matchRepository.save(
        Match.builder()
            .name(generateMatchName(team1, team2))
            .status(MatchStatus.LIVE)
            .primaryProvider(
                Provider.getPrimaryProvider().orElse(Provider.getSecondaryProvider()).getName())
            .build());
  }

  private String generateMatchName(String team1, String team2) {
    return team1 + " Vs " + team2 + " " + Instant.now().atZone(ZoneId.systemDefault()).getYear();
  }

  public void updateMatchStatusToFinishIfNotAlreadyDone() {}
}
