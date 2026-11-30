package com.lmda.app.service;

import com.lmda.app.common.dto.PollDataDto;
import java.net.URI;
import java.time.Instant;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class ProviderBAPIIntegration {

  String getSnapshotUrl = "http://localhost:8088/data-aggregator/provider/matches/%s/score";
  String getCommentaryUrl =
      "http://localhost:8088/data-aggregator/provider/matches/%s/commentary?lastCommentaryAt=%s";
  Instant now;

  public PollDataDto getSnapshot(String providerMatchId) {
    try {
      return RestClient.create()
          .get()
          .uri(URI.create(String.format(getSnapshotUrl, providerMatchId)))
          .retrieve()
          .body(PollDataDto.class);
    } catch (Exception e) {
      log.error("Exception occurred while sending webhook to data-aggregator!!", e);
    }
    return null;
  }

  public PollDataDto getCommentaryItems(String providerMatchId) {
    try {
      now = Instant.now();
      return RestClient.create()
          .get()
          .uri(URI.create(String.format(getCommentaryUrl, providerMatchId, now)))
          .retrieve()
          .body(PollDataDto.class);
    } catch (Exception e) {
      log.error("Exception occurred while sending webhook to data-aggregator!!", e);
    }
    return null;
  }
}
