package com.lmda.app.job;

import com.lmda.app.common.dto.PollDataDto;
import com.lmda.app.constants.Provider;
import com.lmda.app.model.Match;
import com.lmda.app.model.ProviderMatchMap;
import com.lmda.app.service.MatchService;
import com.lmda.app.service.ProviderBAPIIntegration;
import com.lmda.app.service.ProviderDataIngestionService;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProviderBPollDataJob {

  private final ProviderDataIngestionService providerDataIngestionService;
  private final ProviderBAPIIntegration providerBAPIIntegration;
  private final MatchService matchService;

  @Value("${poller.provider-b.enabled:true}")
  private boolean enabled;

  @Scheduled(fixedDelayString = "${poller.provider-b.interval-ms:10000}")
  public void runEverySecond() {
    if (!enabled) {
      return;
    }
    pollLiveMatches();
  }

  public void pollLiveMatches() {
    log.info("Provider B Polling data at : {}", Instant.now());
    List<Match> liveMatches = matchService.getActiveMatches();
    if (liveMatches.isEmpty()) {
      log.info("No Live matches are found!!!");
      return;
    }
    List<ProviderMatchMap> providerMappings =
        matchService.findAllByMatchIdAndId_Provider(
            liveMatches.stream().map(Match::getId).toList(), Provider.PROVIDER_B);

    List<String> providerMatchIds =
        providerMappings.stream()
            .map(providerMatchMap -> providerMatchMap.getId().getProviderMatchId())
            .toList();

    if (providerMatchIds.isEmpty()) {
      List<String> discovered = providerBAPIIntegration.getProviderMatchIds();
      providerMatchIds = discovered == null ? List.of() : discovered; // null = provider error
    }

    providerMatchIds.parallelStream().forEach(this::pollProviderBData);
  }

  private void pollProviderBData(String providerMatchId) {
    PollDataDto snapshotPollData = providerBAPIIntegration.getSnapshot(providerMatchId);

    PollDataDto commentaryPollData = providerBAPIIntegration.getCommentaryItems(providerMatchId);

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
