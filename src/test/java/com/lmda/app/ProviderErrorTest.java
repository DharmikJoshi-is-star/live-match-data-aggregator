package com.lmda.app;

import static com.lmda.app.support.TestPayloads.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.lmda.app.constants.Provider;
import com.lmda.app.dto.ScoreData;
import com.lmda.app.job.ProviderBPollDataJob;
import com.lmda.app.support.IntegrationTest;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Provider B is unavailable: every request gets HTTP 503. A real polling pass must leave the last
 * good stored score and commentary in place.
 */
class ProviderErrorTest extends IntegrationTest {

  private static final AtomicInteger REQUESTS = new AtomicInteger();
  private static final HttpServer FAILING_PROVIDER_B = startFailingServer();

  @Autowired private ProviderBPollDataJob pollJob;

  private static HttpServer startFailingServer() {
    try {
      HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
      server.createContext(
          "/",
          exchange -> {
            REQUESTS.incrementAndGet();
            exchange.sendResponseHeaders(503, -1);
            exchange.close();
          });
      server.start();
      return server;
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  @DynamicPropertySource
  static void providerB(DynamicPropertyRegistry registry) {
    registry.add(
        "provider-b.base-url",
        () ->
            "http://localhost:" + FAILING_PROVIDER_B.getAddress().getPort() + "/provider/matches");
  }

  @AfterAll
  static void stopServer() {
    FAILING_PROVIDER_B.stop(0);
  }

  @Test
  void providerErrorLeavesLastGoodStateAvailable() {
    // Last good state from an earlier successful poll
    ingestion.ingestFromPollProvider(scorePoll(snapshot(13, 1, 10, 1, "1.1")));
    ingestion.ingestFromPollProvider(
        commentaryPoll(ball("b1", 70, 1, "four"), ball("b2", 71, 1, "out")));
    Long matchId = matchIdFor(PROVIDER_B, B_MATCH_ID);
    REQUESTS.set(0);

    pollJob.pollLiveMatches(); // provider answers 503

    assertThat(REQUESTS.get()).as("the poller did call the provider").isGreaterThan(0);
    ScoreData score = score(matchId, Provider.PROVIDER_B);
    assertThat(score.runs()).isEqualTo(10);
    assertThat(score.wickets()).isEqualTo(1);
    assertThat(ballIds(commentary(matchId, Provider.PROVIDER_B))).containsExactly("b1", "b2");
  }
}
