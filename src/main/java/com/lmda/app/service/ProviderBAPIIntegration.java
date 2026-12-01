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

  private final String pollProviderBaseUrl =
      "http://localhost:8088/data-aggregator/provider/matches";
  private final String getSnapshotEndPoint = "/%s/score";
  private final String getCommentaryEndPoint = "/%s/commentary?lastCommentaryAt=%s";

  public PollDataDto getSnapshot(String providerMatchId) {
    try {
      return RestClient.create()
          .get()
          .uri(
              URI.create(String.format(pollProviderBaseUrl + getSnapshotEndPoint, providerMatchId)))
          .retrieve()
          .body(PollDataDto.class);
    } catch (Exception e) {
      log.error("Exception occurred while sending webhook to data-aggregator!!", e);
    }
    return null;
  }

  public PollDataDto getCommentaryItems(String providerMatchId, Instant lastCommentaryAt) {
    try {
      return RestClient.create()
          .get()
          .uri(
              URI.create(
                  String.format(
                      pollProviderBaseUrl + getCommentaryEndPoint,
                      providerMatchId,
                      lastCommentaryAt)))
          .retrieve()
          .body(PollDataDto.class);
    } catch (Exception e) {
      log.error("Exception occurred while sending webhook to data-aggregator!!", e);
    }
    return null;
  }
}
