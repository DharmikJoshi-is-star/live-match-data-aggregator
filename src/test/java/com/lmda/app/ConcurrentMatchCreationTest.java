package com.lmda.app;

import static com.lmda.app.support.TestPayloads.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.lmda.app.support.IntegrationTest;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class ConcurrentMatchCreationTest extends IntegrationTest {

  @Test
  void bothProvidersSeeingANewMatchTogetherCreateOnlyOneMatch() throws Exception {
    ExecutorService pool = Executors.newFixedThreadPool(2);
    CountDownLatch start = new CountDownLatch(1);
    try {
      Future<?> push =
          pool.submit(
              () -> {
                start.await();
                return ingestion.ingestFromPushProvider(
                    push("d1", snapshot(1, 1, 4, 0, "0.4"), ball("b1", 1, 1, "four")));
              });
      Future<?> poll =
          pool.submit(
              () -> {
                start.await();
                ingestion.ingestFromPollProvider(scorePoll(snapshot(10, 1, 4, 0, "0.4")));
                return null;
              });

      start.countDown(); // release both at the same moment
      push.get();
      poll.get();
    } finally {
      pool.shutdownNow();
    }

    assertThat(countRows("matches")).isEqualTo(1);
    assertThat(matchIdFor(PROVIDER_A, A_MATCH_ID)).isEqualTo(matchIdFor(PROVIDER_B, B_MATCH_ID));
  }
}
