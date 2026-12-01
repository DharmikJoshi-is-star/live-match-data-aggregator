package com.lmda.app;

import static com.lmda.app.support.TestPayloads.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.lmda.app.constants.ProviderRespStatus;
import com.lmda.app.dto.CommentaryDetails.CommentaryItem;
import com.lmda.app.dto.ScoreData;
import com.lmda.app.support.IntegrationTest;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Provider A (push) scenarios. Score notation is runs/wickets; d1..d5 are deliveryIds and b1..b4
 * are ballIds.
 */
class PushIngestionTest extends IntegrationTest {

  private void step1() {
    ingestion.ingestFromPushProvider(
        push("d1", snapshot(1, 1, 4, 0, "0.4"), ball("b1", 1, 1, "four")));
  }

  private void step2() {
    ingestion.ingestFromPushProvider(
        push("d2", snapshot(2, 1, 4, 1, "0.5"), ball("b2", 2, 1, "out")));
  }

  private void step4() {
    ingestion.ingestFromPushProvider(
        push("d4", snapshot(4, 1, 10, 1, "1.1"), ball("b4", 4, 1, "two runs")));
  }

  private void step5LateDelivery() {
    ingestion.ingestFromPushProvider(
        push("d3", snapshot(3, 1, 8, 1, "1.0"), ball("b3", 3, 1, "dot")));
  }

  private Long matchId() {
    return matchIdFor(PROVIDER_A, A_MATCH_ID);
  }

  @Test
  void orderedIngestion() {
    step1();
    step2();

    ScoreData score = score(matchId(), null);
    assertThat(score.runs()).isEqualTo(4);
    assertThat(score.wickets()).isEqualTo(1);
    assertThat(score.overs()).isEqualTo("0.5");
    assertThat(score.status()).isEqualTo("LIVE");
    assertThat(ballIds(commentary(matchId(), null))).containsExactly("b1", "b2");
  }

  @Test
  void duplicatePushDeliveryLeavesStateUnchanged() {
    step1();
    step2();

    // Retry of d2 with the identical payload
    ProviderRespStatus retry =
        ingestion.ingestFromPushProvider(
            push("d2", snapshot(2, 1, 4, 1, "0.5"), ball("b2", 2, 1, "out")));
    // Same deliveryId again, but carrying different (newer-looking) data: still a duplicate
    ProviderRespStatus sameIdDifferentData =
        ingestion.ingestFromPushProvider(
            push("d2", snapshot(9, 1, 99, 9, "9.9"), ball("b2", 2, 5, "CHANGED")));

    assertThat(retry).isEqualTo(ProviderRespStatus.DUPLICATE);
    assertThat(sameIdDifferentData).isEqualTo(ProviderRespStatus.DUPLICATE);

    ScoreData score = score(matchId(), null);
    assertThat(score.runs()).isEqualTo(4);
    assertThat(score.wickets()).isEqualTo(1);
    List<CommentaryItem> items = commentary(matchId(), null);
    assertThat(ballIds(items)).containsExactly("b1", "b2");
    assertThat(items.get(1).text()).isEqualTo("out");
    assertThat(items.get(1).revision()).isEqualTo(1);
    assertThat(countRows("webhook_deliveries")).isEqualTo(2);
  }

  @Test
  void olderSnapshotAfterNewerKeepsNewerScoreAndStillStoresLateBallInOrder() {
    step1();
    step2();
    step4(); // (4,1) = 10/1 with ball b4
    step5LateDelivery(); // older (3,1) = 8/1 arrives late, with ball b3

    ScoreData score = score(matchId(), null);
    assertThat(score.runs()).isEqualTo(10);
    assertThat(score.wickets()).isEqualTo(1);
    assertThat(score.overs()).isEqualTo("1.1");
    assertThat(ballIds(commentary(matchId(), null))).containsExactly("b1", "b2", "b3", "b4");
  }

  @Test
  void commentaryCorrectionReplacesTextAndKeepsScore() {
    step1();
    step2();
    step4();
    step5LateDelivery();

    // d5: snapshot (4,1) repeated (not strictly newer) + b2 revision 2
    ProviderRespStatus result =
        ingestion.ingestFromPushProvider(
            push("d5", snapshot(4, 1, 10, 1, "1.1"), ball("b2", 2, 2, "out, review stays out")));
    // The original b2 revision 1 delivered late must not undo the correction
    ingestion.ingestFromPushProvider(push("d6", null, ball("b2", 2, 1, "out")));

    assertThat(result).isEqualTo(ProviderRespStatus.ACKNOWLEDGED);
    assertThat(score(matchId(), null).runs()).isEqualTo(10);

    List<CommentaryItem> items = commentary(matchId(), null);
    assertThat(ballIds(items)).containsExactly("b1", "b2", "b3", "b4"); // one b2 only
    CommentaryItem b2 = items.get(1);
    assertThat(b2.revision()).isEqualTo(2);
    assertThat(b2.text()).isEqualTo("out, review stays out");
  }

  @Test
  void scoreCorrectionWithHigherRevisionIsApplied() {
    step1();
    step2();
    step4(); // (4,1) = 10/1

    ingestion.ingestFromPushProvider(push("d7", snapshot(4, 2, 9, 1, "1.1"), null)); // (4,2) = 9/1

    assertThat(score(matchId(), null).runs()).isEqualTo(9);
  }
}
