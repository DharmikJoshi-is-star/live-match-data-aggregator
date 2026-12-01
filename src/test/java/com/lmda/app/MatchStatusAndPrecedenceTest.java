package com.lmda.app;

import static com.lmda.app.support.TestPayloads.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import com.lmda.app.support.IntegrationTest;
import org.junit.jupiter.api.Test;

/**
 * Precedence rule: clients see the primary provider (A); while A has no snapshot they see the
 * secondary (B). Score, commentary and match status all follow the same provider.
 */
class MatchStatusAndPrecedenceTest extends IntegrationTest {

  private MatchStatus storedStatus(Long matchId) {
    return matchService.getMatchById(matchId).getStatus();
  }

  @Test
  void matchStatusFollowsAppliedSnapshotsOnly() {
    ingestion.ingestFromPushProvider(
        push("d1", snapshot(1, 1, MatchStatus.SCHEDULED, 0, 0, "0.0"), null));
    Long matchId = matchIdFor(PROVIDER_A, A_MATCH_ID);
    assertThat(storedStatus(matchId)).isEqualTo(MatchStatus.SCHEDULED);

    ingestion.ingestFromPushProvider(
        push("d3", snapshot(3, 1, MatchStatus.INNINGS_BREAK, 40, 3, "5.0"), null));
    assertThat(storedStatus(matchId)).isEqualTo(MatchStatus.INNINGS_BREAK);

    // A delayed older snapshot must not move the status back
    ingestion.ingestFromPushProvider(push("d2", snapshot(2, 1, MatchStatus.LIVE, 38, 3, "4.5"), null));

    assertThat(storedStatus(matchId)).isEqualTo(MatchStatus.INNINGS_BREAK);
    assertThat(score(matchId, null).status()).isEqualTo("INNINGS_BREAK");
  }

  @Test
  void secondaryProviderIsServedUntilPrimarySendsData() {
    // Only Provider B has data so far
    ingestion.ingestFromPollProvider(scorePoll(snapshot(13, 1, MatchStatus.LIVE, 10, 1, "1.1")));
    ingestion.ingestFromPollProvider(commentaryPoll(ball("b-ball-1", 70, 1, "four from B")));
    Long matchId = matchIdFor(PROVIDER_B, B_MATCH_ID);

    assertThat(score(matchId, null).source()).isEqualTo(PROVIDER_B);
    assertThat(matchService.getMatchCommentary(matchId, null, null, null).source())
        .isEqualTo(PROVIDER_B);
    assertThat(ballIds(commentary(matchId, null))).containsExactly("b-ball-1");
    assertThat(storedStatus(matchId)).isEqualTo(MatchStatus.LIVE);

    // Primary provider A starts sending: score, commentary and status switch to A together
    ingestion.ingestFromPushProvider(
        push("d1", snapshot(1, 1, MatchStatus.INNINGS_BREAK, 12, 1, "1.3"), ball("a-ball-1", 1, 1, "two from A")));
    assertThat(matchIdFor(PROVIDER_A, A_MATCH_ID)).isEqualTo(matchId);

    assertThat(score(matchId, null).source()).isEqualTo(PROVIDER_A);
    assertThat(score(matchId, null).runs()).isEqualTo(12);
    assertThat(matchService.getMatchCommentary(matchId, null, null, null).source())
        .isEqualTo(PROVIDER_A);
    assertThat(ballIds(commentary(matchId, null))).containsExactly("a-ball-1");
    assertThat(storedStatus(matchId)).isEqualTo(MatchStatus.INNINGS_BREAK);

    // A newer B snapshot is stored, but no longer decides the match status
    ingestion.ingestFromPollProvider(scorePoll(snapshot(14, 1, MatchStatus.COMPLETED, 20, 2, "2.0")));
    assertThat(storedStatus(matchId)).isEqualTo(MatchStatus.INNINGS_BREAK);
  }
}
