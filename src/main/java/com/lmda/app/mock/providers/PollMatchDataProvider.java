package com.lmda.app.mock.providers;

import com.lmda.app.common.dto.MatchCommentaryDto;
import com.lmda.app.common.dto.MatchSnapshotDto;
import com.lmda.app.common.dto.PollDataDto;
import com.lmda.app.constants.Provider;
import com.lmda.app.mock.cricketmatch.CricketMatch;
import com.lmda.app.mock.providers.constant.RevisionType;
import com.lmda.app.mock.providers.helper.ProviderDataHelper;
import com.lmda.app.mock.repository.ProviderBMatchDataRepo;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PollMatchDataProvider extends MatchDataProvider {

  private static final String PROVIDER_MATCH_ID_PREFIX = "b-";
  private final ProviderBMatchDataRepo providerBMatchDataRepo;
  protected List<PollDataDto> delay = new ArrayList<>();
  protected List<PollDataDto> revisions = new ArrayList<>();

  @Autowired
  public PollMatchDataProvider(ProviderBMatchDataRepo providerBMatchDataRepo) {
    super(Provider.PROVIDER_B.getName());
    this.providerBMatchDataRepo = providerBMatchDataRepo;
  }

  @Override
  public void consume(CricketMatch cricketMatch) {
    String providerMatchId = PROVIDER_MATCH_ID_PREFIX + cricketMatch.getId();
    sequence += 1;
    Instant now = Instant.now();
    String ballId =
        ProviderDataHelper.generateBallId(cricketMatch.getInnings(), cricketMatch.getCurrentOver());
    MatchSnapshotDto matchSnapshotDto = MatchSnapshotDto.from(sequence, 1, cricketMatch, now);
    MatchCommentaryDto matchCommentaryDto =
        MatchCommentaryDto.from(ballId, sequence, 1, cricketMatch, now);

    PollDataDto pollDataDto =
        PollDataDto.builder()
            .team1(cricketMatch.getTeam1())
            .team2(cricketMatch.getTeam2())
            .provider(providerId)
            .providerMatchId(providerMatchId)
            .snapshot(matchSnapshotDto)
            .commentary(matchCommentaryDto)
            .build();

    boolean saveToRepo = true;

    boolean holdOrReviseTheMatchScore = ProviderDataHelper.getRandomFlag(randomInstance);
    if (holdOrReviseTheMatchScore) {
      if (toggleDataHoldAndRevision) {
        // Hold the data
        delay.add(pollDataDto);
        saveToRepo = false;
      } else {
        // Revision the data

        PollDataDto revision = pollDataDto.clone();

        if (RevisionType.SNAPSHOT.equals(revisionType)) {
          // Reducing 1 run from snapshot to correct later in revision
          pollDataDto.getSnapshot().setRuns(pollDataDto.getSnapshot().getRuns() - 1);
          revision.getSnapshot().setRevision(2);
          revision.setCommentary(null);
        } else {
          pollDataDto
              .getCommentary()
              .setText("Revision commentary 123: " + pollDataDto.getCommentary().getText());
          revision.setSnapshot(null);
          revision.getCommentary().setRevision(2);
        }

        triggerRevision = !triggerRevision;
        revisionType = revisionType.toggle();
        revisions.add(revision);
      }
      toggleDataHoldAndRevision = !toggleDataHoldAndRevision;
    }

    if (saveToRepo) {
      providerBMatchDataRepo.updatePollDataDto(providerMatchId, pollDataDto);
      providerBMatchDataRepo.updateSnapshot(providerMatchId, matchSnapshotDto);
      providerBMatchDataRepo.addCommentary(providerMatchId, matchCommentaryDto);

      if (!delay.isEmpty()) {
        delay.forEach(
            delayedMatchData -> {
              providerBMatchDataRepo.updatePollDataDto(providerMatchId, pollDataDto);
              providerBMatchDataRepo.updateSnapshot(
                  providerMatchId, delayedMatchData.getSnapshot());
              providerBMatchDataRepo.addCommentary(
                  providerMatchId, delayedMatchData.getCommentary());
            });
        delay = new ArrayList<>();
      }
    }

    if (triggerRevision) {
      // Update the deliveryId before to current one
      // fetch from revision and trigger

      if (!revisions.isEmpty()) {
        revisions.forEach(
            revisionMatchData -> {
              providerBMatchDataRepo.updatePollDataDto(providerMatchId, pollDataDto);
              providerBMatchDataRepo.updateSnapshot(
                  providerMatchId, revisionMatchData.getSnapshot());
              providerBMatchDataRepo.addCommentary(
                  providerMatchId, revisionMatchData.getCommentary());
            });
        revisions = new ArrayList<>();
      }
    }
  }
}
