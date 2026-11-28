package com.lmda.app.mock.providers.webhook;

import com.lmda.app.common.dto.PushDataDto;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
public class MatchUpdatesToDataAggregator {

  private final ObjectMapper objectMapper = new ObjectMapper();
  private final String url = "http://localhost:8088/data-aggregator/webhook/live-match-data";

  public void triggerWebhook(PushDataDto pushDataDto) {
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
    } catch (IOException e) {

      log.error("IOException occurred while sending webhook to data-aggregator!!", e);
    } catch (InterruptedException e) {
      log.error("InterruptedException occurred while sending webhook to data-aggregator!!", e);
    }
  }
}
