package com.lmda.app.job;

import com.lmda.app.common.dto.PollDataDto;
import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import com.lmda.app.model.Match;
import com.lmda.app.model.ProviderMatchMap;
import com.lmda.app.service.MatchService;
import com.lmda.app.service.ProviderBAPIIntegration;
import com.lmda.app.service.ProviderDataIngestionService;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class ProviderBPollDataJob {

  private ProviderDataIngestionService providerDataIngestionService;
  private ProviderBAPIIntegration providerBAPIIntegration;
  private MatchService matchService;

  @Scheduled(fixedDelay = 30000)
  public void runEverySecond() {
    log.info("Provider B Polling data at : {}", Instant.now());
    List<Match> liveMatches = matchService.getMatchByStatus(MatchStatus.LIVE);
    if (liveMatches.isEmpty()) {
      log.info("No Live matches are found!!!");
      return;
    }
    List<ProviderMatchMap> providerMappings =
        matchService.findAllByMatchId(liveMatches.stream().map(Match::getId).toList());
    providerMappings.parallelStream()
        .forEach(
            providerMatchMap -> pollProviderBData(providerMatchMap.getId().getProviderMatchId()));
  }

  private void pollProviderBData(String providerMatchId) {
    PollDataDto snapshotPollData = providerBAPIIntegration.getSnapshot(providerMatchId);

    // TODO cache the last commentary timestamp and only poll for new commentary items after that
    // timestamp
    Instant lastCommentaryAt = Instant.now();

    PollDataDto commentaryPollData =
        providerBAPIIntegration.getCommentaryItems(providerMatchId, lastCommentaryAt);

    if (snapshotPollData != null) {
      providerDataIngestionService.ingestFromPollProvider(snapshotPollData);
    }
    if (commentaryPollData != null) {
      providerDataIngestionService.ingestFromPollProvider(commentaryPollData);
    }

    log.info(
        "Successfully!! Polled data from provider B for provider matchId: {}", providerMatchId);
  }
}
