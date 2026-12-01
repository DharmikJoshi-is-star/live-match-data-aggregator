package com.lmda.app.service;

import com.lmda.app.common.dto.PollDataDto;
import java.net.URI;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class ProviderBAPIIntegration {

  @Value("${provider-b.base-url:http://localhost:8088/data-aggregator/provider/matches}")
  private String pollProviderBaseUrl;

  private final String getSnapshotEndPoint = "/%s/score";
  private final String getCommentaryEndPoint = "/%s/commentary";

  public List<String> getProviderMatchIds() {
    try {
      return RestClient.create()
          .get()
          .uri(URI.create(String.format(pollProviderBaseUrl)))
          .retrieve()
          .body(new ParameterizedTypeReference<List<String>>() {});
    } catch (Exception e) {
      log.error("Exception occurred while sending webhook to data-aggregator!!", e);
    }
    return null;
  }

  public PollDataDto getSnapshot(String providerMatchId) {
    try {
      return RestClient.create()
          .get()
          .uri(
              URI.create(String.format(pollProviderBaseUrl + getSnapshotEndPoint, providerMatchId)))
          .retrieve()
          .body(PollDataDto.class);
    } catch (Exception e) {
      log.error("Exception occurred while polling snapshot details to mock service!!", e);
    }
    return null;
  }

  public PollDataDto getCommentaryItems(String providerMatchId) {
    try {
      return RestClient.create()
          .get()
          .uri(
              URI.create(
                  String.format(pollProviderBaseUrl + getCommentaryEndPoint, providerMatchId)))
          .retrieve()
          .body(PollDataDto.class);
    } catch (Exception e) {
      log.error("Exception occurred while polling Commentary details to mock service!!", e);
    }
    return null;
  }
}
