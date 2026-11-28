package com.lmda.app.mock.cricketmatch;

import com.lmda.app.mock.cricketmatch.constant.Commentary;
import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import com.lmda.app.mock.cricketmatch.helper.MatchHelper;
import java.time.Instant;
import lombok.Getter;

@Getter
public class CricketMatch implements Cloneable {
  private static final Float MAX_OVER_MATCH = 20F;
  private final Float totalOvers;
  private Instant instant;

  @Getter private MatchStatus status;
  @Getter private int innings;
  private Integer totalRuns;
  private Integer wickets;
  private Integer currentBall = 0;
  @Getter private Integer completedOvers = 0;
  @Getter private Float currentOver;
  private String liveCommentaryText;
  private Integer runOnCurrentBall;

  private boolean isWicket;
  private int secondInningsTarget;

  public CricketMatch(Float maxOvers) {
    this.totalOvers = maxOvers > MAX_OVER_MATCH ? MAX_OVER_MATCH : maxOvers;
  }

  public void start() {
    innings = 1;
    status = MatchStatus.LIVE;
    currentOver = 0.0f;
    totalRuns = 0;
    wickets = 0;
    runOnCurrentBall = 0;
    liveCommentaryText = "Match has started.";
    isWicket = false;
  }

  public void nextBall() {
    instant = Instant.now();
    currentBall += 1;

    if (currentBall == 6) {
      currentBall = 0;
      completedOvers += 1;
      liveCommentaryText = "An over finishes.";
    }

    currentOver = completedOvers + (currentBall / 10.0f);

    Integer run = MatchHelper.generateRuns();
    runOnCurrentBall = run;
    totalRuns += run;
    isWicket = MatchHelper.isWicket(run);
    if (isWicket) {
      wickets += 1;
    }
  }

  public boolean isInningsFinished() {
    if (currentOver >= totalOvers || wickets >= 10) {
      if (innings == 1) {
        innings += 1;
        secondInningsTarget = totalRuns;
        completedOvers = 0;
        currentBall = 0;
        currentOver = 0.0f;
        totalRuns = 0;
        wickets = 0;
        runOnCurrentBall = 0;
        liveCommentaryText = Commentary.SECOND_INNINGS_BEGIN;
        isWicket = false;
      } else {
        status = MatchStatus.FINISH;
        liveCommentaryText = Commentary.MATCH_FINISH;
        if (totalRuns > secondInningsTarget) {
          liveCommentaryText += " " + Commentary.SECOND_INNINGS_WINS;
        } else if (totalRuns < secondInningsTarget) {
          liveCommentaryText += " " + Commentary.FIRST_INNINGS_WINS;
        } else {
          liveCommentaryText += " " + Commentary.TIE;
        }
      }
      return true;
    }
    return false;
  }

  public void newCommentary() {
    liveCommentaryText = MatchHelper.commentaryText(runOnCurrentBall, isWicket);
  }

  private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CricketMatch.class);

  public void printLiveUpdate() {
    log.info(
        "[{}] Innings {} | Status: {} | Score: {}/{} | Overs: {}.{} | Runs this ball: {} | {}",
        this.getInstant(),
        this.getInnings(),
        this.getStatus(),
        this.getTotalRuns(),
        this.getWickets(),
        this.getCompletedOvers(),
        this.getCurrentBall(),
        this.getRunOnCurrentBall(),
        this.getLiveCommentaryText());
  }

  @Override
  public CricketMatch clone() {
    try {
      return (CricketMatch) super.clone();
    } catch (CloneNotSupportedException e) {
      throw new RuntimeException(e);
    }
  }
}
