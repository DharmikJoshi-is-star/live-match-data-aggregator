package com.lmda.app.mock.providers;

import com.lmda.app.common.dto.*;
import com.lmda.app.mock.cricketmatch.CricketMatch;
import com.lmda.app.mock.providers.constant.RevisionType;
import com.lmda.app.mock.providers.helper.ProviderDataHelper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Stack;
import java.util.concurrent.atomic.AtomicInteger;

public class PushMatchDataProvider {

  private final Random randomInstance = new Random();

  private boolean toggleDataHoldAndRevision = true;
  private RevisionType revisionType = RevisionType.SNAPSHOT;

  private boolean triggerRevision = false;

  private Stack<PushDataDto> delay = new Stack<>();
  private List<PushDataDto> revisions = new ArrayList<>();

  private final String providerId;
  private final String providerMatchId;
  private final AtomicInteger deliverId = new AtomicInteger(0);
  private int sequence;

  public PushMatchDataProvider(String providerId, String providerMatchId) {
    this.providerId = providerId;
    this.providerMatchId = providerMatchId;
  }

  public void readMatchData(CricketMatch cricketMatch) {

    sequence += 1;

    String ballId =
        ProviderDataHelper.generateBallId(cricketMatch.getInnings(), cricketMatch.getCurrentOver());

    MatchSnapshotDto matchSnapshotDto = MatchSnapshotDto.from(sequence, 1, cricketMatch, null);
    MatchCommentaryDto matchCommentaryDto =
        MatchCommentaryDto.from(ballId, sequence, 1, cricketMatch, null);

    PushDataDto pushDataDto =
        new PushDataDto(
            providerId,
            updateAndGetDeliveryId(),
            Instant.now(),
            providerMatchId,
            matchSnapshotDto,
            matchCommentaryDto);

    boolean triggerToWebhook = true;

    boolean holdOrReviseTheMatchScore = ProviderDataHelper.getRandomFlag(randomInstance);
    if (holdOrReviseTheMatchScore) {
      if (toggleDataHoldAndRevision) {
        // Hold the data
        delay.add(pushDataDto);
        triggerToWebhook = false;
      } else {
        // Revision the data

        PushDataDto revision = pushDataDto.clone();
        revision.getSnapshot().setRevision(revision.getSnapshot().getRevision() + 1);

        if (RevisionType.SNAPSHOT.equals(revisionType)) {
          // Reducing 1 run from snapshot to correct later in revision
          pushDataDto.getSnapshot().setRuns(pushDataDto.getSnapshot().getRuns() - 1);
          revision.setCommentary(null);
        } else {
          pushDataDto.getCommentary().setText("Revision: " + pushDataDto.getCommentary().getText());
          revision.setSnapshot(null);
        }
        triggerRevision = !triggerRevision;
        revisionType = revisionType.toggle();
        revisions.add(revision);
      }
      toggleDataHoldAndRevision = !toggleDataHoldAndRevision;
    }

    if (triggerToWebhook) {
      // Deliver to the webhook
      // Deliver delay snapshots too
    }

    if (triggerRevision) {
      // Update the deliveryId before to current one
      // fetch from revision and trigger
    }
  }

  private String updateAndGetDeliveryId() {
    deliverId.addAndGet(1);
    return "d" + 1000 + deliverId.get();
  }
}
