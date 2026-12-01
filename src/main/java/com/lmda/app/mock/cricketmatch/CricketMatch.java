package com.lmda.app.mock.cricketmatch;

import com.lmda.app.mock.cricketmatch.constant.Commentary;
import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import com.lmda.app.mock.cricketmatch.helper.MatchHelper;
import java.time.Instant;
import lombok.Getter;

@Getter
public class CricketMatch implements Cloneable {

  private String id;
  private String team1;
  private String team2;
  private static final Float MAX_OVER_MATCH = 20F;
  private Float totalOvers = 0f;
  private Instant instant;

  @Getter private MatchStatus status;
  @Getter private int innings;
  private Integer totalRuns = 0;
  private Integer wickets = 0;
  private Integer currentBall = 0;
  @Getter private Integer completedOvers = 0;
  @Getter private Float currentOver = 0f;
  private String liveCommentaryText;
  private Integer runOnCurrentBall = 0;

  private boolean isWicket;
  private Integer secondInningsTarget = Integer.MAX_VALUE;

  public CricketMatch(String id, String team1, String team2, Float maxOvers) {
    this.id = id;
    this.team1 = team1;
    this.team2 = team2;
    this.totalOvers = maxOvers > MAX_OVER_MATCH ? MAX_OVER_MATCH : maxOvers;
  }

  public void scheduled() {
    status = MatchStatus.SCHEDULED;
    liveCommentaryText =
        String.format(
            "%s over match id %s is scheduled between %s vs %s", totalOvers, id, team1, team2);
    isWicket = false;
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
    if (status == MatchStatus.INNINGS_BREAK) {
      status = MatchStatus.LIVE;
    }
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
    if (currentOver >= totalOvers || wickets >= 10 || totalRuns > secondInningsTarget) {
      if (innings == 1) {
        innings += 1;
        secondInningsTarget = totalRuns;
        completedOvers = 0;
        currentBall = 0;
        currentOver = 0.0f;
        totalRuns = 0;
        wickets = 0;
        runOnCurrentBall = 0;
        status = MatchStatus.INNINGS_BREAK;
        liveCommentaryText = String.format(Commentary.INNINGS_BREAK, secondInningsTarget + 1);
        isWicket = false;
      } else {
        status = MatchStatus.COMPLETED;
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

  public void abandon() {
    status = MatchStatus.ABANDONED;
    liveCommentaryText = Commentary.MATCH_ABANDONED;
    isWicket = false;
  }

  public boolean isMatchOver() {
    return status == MatchStatus.COMPLETED || status == MatchStatus.ABANDONED;
  }

  public void newCommentary() {
    liveCommentaryText = MatchHelper.commentaryText(runOnCurrentBall, isWicket);
  }

  private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CricketMatch.class);

  public void printLiveUpdate() {
    if (this.status == MatchStatus.LIVE) {
      log.info(" Status: {} | {}", MatchStatus.LIVE, this.getLiveCommentaryText());
    } else {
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
