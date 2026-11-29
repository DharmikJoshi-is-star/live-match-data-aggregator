package com.lmda.app.mock.providers.webhook;

import com.lmda.app.common.dto.PushDataDto;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
public class MatchUpdatesToDataAggregator {

  private final ObjectMapper objectMapper = new ObjectMapper();
  private final String url = "http://localhost:8088/data-aggregator/webhook/live-match-data";

  @Retryable(
      includes = {IOException.class},
      maxRetries = 3, // 1 initial attempt + up to 3 retries
      delay = 1000, // 1 second initial delay
      multiplier = 2.0 // Exponential backoff (1s, 2s, 4s)
      )
  public void triggerWebhookHandleRetry(PushDataDto pushDataDto)
      throws IOException, InterruptedException {
    HttpClient httpClient = HttpClient.newHttpClient();

    HttpRequest request =
        HttpRequest.newBuilder(URI.create(url))
            .header("Content-Type", "application/json")
            .POST(
                HttpRequest.BodyPublishers.ofString(
                    objectMapper.writer().writeValueAsString(pushDataDto)))
            .build();
    HttpResponse.BodyHandler<Void> responseBodyHandler = HttpResponse.BodyHandlers.discarding();
    try {
      httpClient.send(request, responseBodyHandler);
    } catch (InterruptedException e) {
      log.error("InterruptedException occurred while sending webhook to data-aggregator!!", e);
      throw e;
    }
  }

  public void triggerWebhook(PushDataDto pushDataDto) {
    try {
      triggerWebhookHandleRetry(pushDataDto);
    } catch (Exception e) {
      log.error("InterruptedException occurred while sending webhook to data-aggregator!!", e);
      // PUSH TO QUEUE
    }
  }
}
