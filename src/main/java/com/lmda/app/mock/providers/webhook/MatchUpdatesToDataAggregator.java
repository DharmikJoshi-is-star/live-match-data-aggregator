package com.lmda.app.mock.providers.webhook;

import com.lmda.app.common.dto.PushDataDto;
import java.net.URI;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
public class MatchUpdatesToDataAggregator {

  private final ObjectMapper objectMapper = new ObjectMapper();

  /** Aggregator webhook this mock provider POSTs to. Set with provider-a.webhook-url. */
  @Value("${provider-a.webhook-url:http://localhost:8088/data-aggregator/webhook/live-match-data}")
  private String url;

  @Retryable(
      includes = {RuntimeException.class},
      maxRetries = 3, // 1 initial attempt + up to 3 retries
      delay = 1000, // 1 second initial delay
      multiplier = 2.0 // Exponential backoff (1s, 2s, 4s)
      )
  public void triggerWebhookHandleRetry(PushDataDto pushDataDto) {
    try {
      @Nullable Map response =
          RestClient.create()
              .post()
              .uri(URI.create(url))
              .header("Content-Type", "application/json")
              .body(objectMapper.writer().writeValueAsString(pushDataDto))
              .retrieve()
              .body(Map.class);
      log.info("Webhook response status: {} to data-aggregator!!", response);
    } catch (Exception e) {
      log.error("Exception occurred while calling the data-aggregator webhook!", e);
      throw new RuntimeException("Exception occurred while calling the data-aggregator webhook");
    }
  }

  public void triggerWebhook(PushDataDto pushDataDto) {
    try {
      triggerWebhookHandleRetry(pushDataDto);
    } catch (Exception e) {
      log.error("RuntimeException occurred while sending webhook to data-aggregator!!", e);
      // PUSH TO QUEUE
    }
  }
}
