package com.lmda.app;

import static com.lmda.app.support.TestPayloads.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.lmda.app.constants.Provider;
import com.lmda.app.dto.ScoreData;
import com.lmda.app.support.IntegrationTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

/** Provider B (poll) scenarios. Provider B numbers its sequences independently of Provider A. */
class PollIngestionTest extends IntegrationTest {

  private Long matchId() {
    return matchIdFor(PROVIDER_B, B_MATCH_ID);
  }

  @Test
  void repeatedIdenticalPollsDoNotDuplicateBalls() {
    for (int i = 0; i < 3; i++) {
      ingestion.ingestFromPollProvider(scorePoll(snapshot(13, 1, 10, 1, "1.1")));
      ingestion.ingestFromPollProvider(
          commentaryPoll(ball("b1", 70, 1, "four"), ball("b2", 71, 1, "out")));
    }

    assertThat(countRows("commentary")).isEqualTo(2);
    assertThat(countRows("provider_snapshot")).isEqualTo(1);
    assertThat(ballIds(commentary(matchId(), Provider.PROVIDER_B))).containsExactly("b1", "b2");
    assertThat(score(matchId(), Provider.PROVIDER_B).runs()).isEqualTo(10);
  }

  @Test
  void stalePollLosesToNewerStoredSnapshotEvenWithFresherTimestamp() {
    ingestion.ingestFromPollProvider(
        scorePoll(snapshot(13, 1, 10, 1, "1.1", Instant.parse("2026-10-22T14:00:00Z"))));

    // Older tuple (11,1) but a later asOf: must still lose
    ingestion.ingestFromPollProvider(
        scorePoll(snapshot(11, 1, 4, 1, "0.5", Instant.parse("2026-10-22T15:00:00Z"))));

    ScoreData score = score(matchId(), Provider.PROVIDER_B);
    assertThat(score.runs()).isEqualTo(10);
    assertThat(score.overs()).isEqualTo("1.1");
  }
}
