package com.lmda.app.mock.providers;

import com.lmda.app.common.dto.MatchCommentaryDto;
import com.lmda.app.common.dto.MatchSnapshotDto;
import com.lmda.app.mock.providers.helper.ProviderDataHelper;
import com.lmda.app.common.dto.PushDataDto;
import com.lmda.app.mock.cricketmatch.CricketMatch;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Stack;

public class PollMatchDataProvider {

  private final List<Integer> randomDecider1Outof13 =
      new ArrayList<>(List.of(0, 2, 4, 6, 8, 10, 3, 12, 14, 16, 18, 20, 22));
  private Random randomDataHoldDecider = new Random();
  private boolean toggleDataHoldAndRevision = true;
  private boolean toggleRevisionType = true;

  private boolean triggerRevisionVersion = true;
  private boolean triggerToWebhook = true;

  private Stack<PushDataDto> delay = new Stack<>();

  private List<PushDataDto> revisions = new ArrayList<>();

  private final String providerId;
  private final String providerMatchId;
  private int deliverId = 1000;
  private int sequence;
  private int revision;

  public PollMatchDataProvider(String providerId, String providerMatchId) {
    this.providerId = providerId;
    this.providerMatchId = providerMatchId;
  }

  public void readMatchData(CricketMatch cricketMatch) {
    sequence += 1;
    revision = 1;

    Instant now = Instant.now();

    MatchSnapshotDto matchSnapshotDto = MatchSnapshotDto.from(sequence, revision, cricketMatch, now);

    String ballId = ProviderDataHelper.generateBallId(cricketMatch.getInnings(), cricketMatch.getCurrentOver());

    MatchCommentaryDto matchCommentaryDto =
        MatchCommentaryDto.from(ballId, sequence, revision, cricketMatch, now);

    deliverId += 1;
    PushDataDto pushDataDto =
        new PushDataDto(
            providerId,
            "d" + deliverId,
            Instant.now(),
            providerMatchId,
                matchSnapshotDto,
                matchCommentaryDto);
    triggerToWebhook = true;
    boolean randomDecider1Outof13 = ProviderDataHelper.getRandomFlag(randomDataHoldDecider);
    if (randomDecider1Outof13) {
      if (toggleDataHoldAndRevision) {
        // Hold the data
        delay.add(pushDataDto);
        triggerToWebhook = false;
      } else {
        // Revision the data

        PushDataDto revision = pushDataDto.clone();
        revision.getSnapshot().setRevision(revision.getSnapshot().getRevision() + 1);

        if (toggleRevisionType) {
          // Reducing 1 run from snapshot to correct later in revision
          pushDataDto.getSnapshot().setRuns(pushDataDto.getSnapshot().getRuns() - 1);
          revision.setCommentary(null);
        } else {
          pushDataDto.getCommentary().setText("Revision: " + pushDataDto.getCommentary().getText());
          revision.setSnapshot(null);
        }
        triggerRevisionVersion = !triggerRevisionVersion;
        toggleRevisionType = !toggleRevisionType;
        revisions.add(revision);
      }
      toggleDataHoldAndRevision = !toggleDataHoldAndRevision;
    }

    if (triggerToWebhook) {
      // Deliver to the DB
      // Deliver delay snapshots too
    }

    if (triggerRevisionVersion) {
      // fetch from revision and DB
    }
  }
}
