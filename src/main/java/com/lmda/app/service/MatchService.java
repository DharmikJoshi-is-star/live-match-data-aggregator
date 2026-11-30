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
import java.util.*;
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
    List<Match> matches = getMatchByStatus(MatchStatus.LIVE);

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

  public Optional<Match> getMatchByNameAndStatus(String name, MatchStatus status) {
    return matchRepository.findByNameAndStatus(name, status);
  }

  public List<ProviderMatchMap> findAllByMatchId(List<Long> matchIds) {
    return providerMatchMapRepository.findByMatchIdIn(matchIds);
  }

  public Optional<ProviderMatchMap> isProviderMatchIdExists(
      String provider, String providerMatchId) {
    return providerMatchMapRepository.findById(
        ProviderMatchMapId.builder().provider(provider).providerMatchId(providerMatchId).build());
  }

  public Optional<ProviderMatchMap> isProviderMatchIdExists(ProviderMatchMapId providerMatchMapId) {
    return providerMatchMapRepository.findById(providerMatchMapId);
  }

  public synchronized Long getOrCreateMatch(PollDataDto pollDataDto) {

    ProviderMatchMapId providerMatchMapId =
        ProviderMatchMapId.builder()
            .provider(pollDataDto.getProvider())
            .providerMatchId(pollDataDto.getProviderMatchId())
            .build();
    Optional<ProviderMatchMap> providerMatchMapOpt =
        providerMatchMapRepository.findById(providerMatchMapId);

    if (providerMatchMapOpt.isPresent()) {
      return providerMatchMapOpt.get().getMatchId();
    }

    log.info(
        "No Mapping found with provider: {} and providerMatchId: {}",
        pollDataDto.getProvider(),
        pollDataDto.getProviderMatchId());

    Optional<Match> matchOpt =
        getMatchByNameAndStatus(
            pollDataDto.getTeam1() + "Vs" + pollDataDto.getTeam2(), MatchStatus.LIVE);

    Long matchId = null;
    if (matchOpt.isEmpty()) {
      matchId =
          createMatch(
              pollDataDto.getTeam1(),
              pollDataDto.getTeam2(),
              pollDataDto.getProvider(),
              pollDataDto.getProviderMatchId());
      log.info(
          "New Match created {} vs {} by provider: {} and providerMatchId {}",
          pollDataDto.getTeam1(),
          pollDataDto.getTeam2(),
          pollDataDto.getProvider(),
          pollDataDto.getProviderMatchId());
    } else {
      matchId = matchOpt.get().getId();
    }

    ProviderMatchMap providerMatchMap = new ProviderMatchMap(providerMatchMapId, matchId);
    providerMatchMapRepository.save(providerMatchMap);

    return matchId;
  }

  public Long getOrCreateMatch(PushDataDto pus) {

    ProviderMatchMapId providerMatchMapId =
        ProviderMatchMapId.builder()
            .provider(pus.getProvider())
            .providerMatchId(pus.getProviderMatchId())
            .build();
    Optional<ProviderMatchMap> providerMatchMapOpt =
        providerMatchMapRepository.findById(providerMatchMapId);

    if (providerMatchMapOpt.isPresent()) {
      return providerMatchMapOpt.get().getMatchId();
    }

    log.info(
        "No Mapping found with provider: {} and providerMatchId: {}",
        pus.getProvider(),
        pus.getProviderMatchId());

    Optional<Match> matchOpt =
        getMatchByNameAndStatus(pus.getTeam1() + "Vs" + pus.getTeam2(), MatchStatus.LIVE);

    Long matchId = null;
    if (matchOpt.isEmpty()) {
      matchId =
          createMatch(pus.getTeam1(), pus.getTeam2(), pus.getProvider(), pus.getProviderMatchId());
      log.info(
          "New Match created {} vs {} by provider: {} and providerMatchId {}",
          pus.getTeam1(),
          pus.getTeam2(),
          pus.getProvider(),
          pus.getProviderMatchId());
    }

    ProviderMatchMap providerMatchMap = new ProviderMatchMap(providerMatchMapId, matchId);
    providerMatchMapRepository.save(providerMatchMap);

    return matchId;
  }

  public synchronized Long createMatch(
      String team1, String team2, String provider, String providerMatchId) {
    Match match =
        new Match(
            null,
            team1 + "Vs" + team2,
            MatchStatus.LIVE,
            Provider.getPrimaryProvider().orElse(null).getName());
    match = matchRepository.save(match);
    return match.getId();
  }

  public Match getMatchById(Long matchId) {
    return matchRepository.findById(matchId).orElse(null);
  }

  public void save(Match match) {
    matchRepository.save(match);
  }
}
