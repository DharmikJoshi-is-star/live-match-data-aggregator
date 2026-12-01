package com.lmda.app.mock.providers;

import com.lmda.app.common.dto.*;
import com.lmda.app.constants.Provider;
import com.lmda.app.mock.cricketmatch.CricketMatch;
import com.lmda.app.mock.providers.constant.RevisionType;
import com.lmda.app.mock.providers.helper.ProviderDataHelper;
import com.lmda.app.mock.providers.webhook.MatchUpdatesToDataAggregator;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PushMatchDataProvider extends MatchDataProvider {

  private static final String PROVIDER_MATCH_ID_PREFIX = "a-";
  private final MatchUpdatesToDataAggregator matchUpdatesToDataAggregator;

  protected List<PushDataDto> delay = new ArrayList<>();
  protected List<PushDataDto> revisions = new ArrayList<>();
  protected List<PushDataDto> duplicate = new ArrayList<>();

  @Autowired
  public PushMatchDataProvider(MatchUpdatesToDataAggregator matchUpdatesToDataAggregator) {
    super(Provider.PROVIDER_A.getName());
    this.matchUpdatesToDataAggregator = matchUpdatesToDataAggregator;
  }

  @Override
  public void consume(CricketMatch cricketMatch) {
    String providerMatchId = PROVIDER_MATCH_ID_PREFIX + cricketMatch.getId();
    sequence += 1;
    Instant now = Instant.now();
    String ballId =
        ProviderDataHelper.generateBallId(cricketMatch);
    MatchSnapshotDto matchSnapshotDto = MatchSnapshotDto.from(sequence, 1, cricketMatch, null);
    MatchCommentaryDto matchCommentaryDto =
        MatchCommentaryDto.from(ballId, sequence, 1, cricketMatch, null);

    PushDataDto pushDataDto =
        PushDataDto.builder()
            .team1(cricketMatch.getTeam1())
            .team2(cricketMatch.getTeam2())
            .provider(providerId)
            .deliveryId(updateAndGetDeliveryId())
            .occurredAt(now)
            .providerMatchId(providerMatchId)
            .snapshot(matchSnapshotDto)
            .commentary(matchCommentaryDto)
            .build();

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

        if (RevisionType.SNAPSHOT.equals(revisionType)) {
          // Reducing 1 run from snapshot to correct later in revision
          pushDataDto.getSnapshot().setRuns(pushDataDto.getSnapshot().getRuns() - 1);
          revision.getSnapshot().setRevision(2);
          revision.setCommentary(null);
        } else {
          duplicate.add(pushDataDto.clone());
          pushDataDto
              .getCommentary()
              .setText("Revision commentary 123: " + pushDataDto.getCommentary().getText());
          revision.setSnapshot(null);
          revision.getCommentary().setRevision(2);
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

      matchUpdatesToDataAggregator.triggerWebhook(pushDataDto);
      if (!delay.isEmpty()) {
        delay.forEach(matchUpdatesToDataAggregator::triggerWebhook);
        delay = new ArrayList<>();
      }
    }

    if (triggerRevision) {
      // Update the deliveryId before to current one
      // fetch from revision and trigger

      if (!duplicate.isEmpty()) {
        duplicate.forEach(matchUpdatesToDataAggregator::triggerWebhook);
        duplicate = new ArrayList<>();
      }

      if (!revisions.isEmpty()) {
        revisions.forEach(
            revisionMatchData -> {
              revisionMatchData.setDeliveryId(updateAndGetDeliveryId());
              matchUpdatesToDataAggregator.triggerWebhook(revisionMatchData);
            });
        revisions = new ArrayList<>();
      }
    }
  }
}
