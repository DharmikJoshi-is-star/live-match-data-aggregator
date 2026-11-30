package com.lmda.app.mock.cricketmatch;

import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import lombok.AllArgsConstructor;
import org.antlr.v4.runtime.misc.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class LiveCricketMatchBroadcast implements ApplicationRunner {

  private final Float maxOvers;
  private final Long ballDelay;

  private final ApplicationEventPublisher applicationEventPublisher;

  @Autowired
  public LiveCricketMatchBroadcast(
      @Value("${cricket.match.match-over:5}") Integer matchOver,
      @Value("${cricket.match.ball-delay:3000}") long ballDelay,
      ApplicationEventPublisher applicationEventPublisher) {
    this.maxOvers = matchOver.floatValue();
    this.ballDelay = ballDelay;
    this.applicationEventPublisher = applicationEventPublisher;
  }

  public void publishLiveCricketMatchUpdates(CricketMatch cricketMatchLiveUpdate) {
    cricketMatchLiveUpdate.printLiveUpdate();
    applicationEventPublisher.publishEvent(cricketMatchLiveUpdate);
  }

  @Override
  public void run(ApplicationArguments args) throws Exception {
    Pair<String, String> match_TeamAVsTeamB = getTeamAVsTeamB();

    int id = new Random().hashCode();
    int count = 3;

    while (count-- > 0) {
      id += 1;
      CricketMatch cricketMatch =
          new CricketMatch(
              "match-" + new Random().hashCode() + "-" + count,
              match_TeamAVsTeamB.a,
              match_TeamAVsTeamB.b,
              maxOvers);

      // Match Scheduled
      cricketMatch.scheduled();
      publishLiveCricketMatchUpdates(cricketMatch);

      // Match Started
      cricketMatch.start();
      publishLiveCricketMatchUpdates(cricketMatch);

      while (!MatchStatus.FINISH.equals(cricketMatch.getStatus())) {
        cricketMatch.nextBall();
        cricketMatch.newCommentary();
        publishLiveCricketMatchUpdates(cricketMatch);
        if (cricketMatch.isInningsFinished()) {
          publishLiveCricketMatchUpdates(cricketMatch);
        }
        Thread.sleep(ballDelay);
      }
    }
  }

  private Pair<String, String> getTeamAVsTeamB() {
    List<String> teams = Arrays.asList("IND", "AUS", "ENG", "NZ", "PAK", "SL", "SA", "WI");
    String team1 = teams.get((int) (Math.random() * 8));
    String team2;
    do {
      team2 = teams.get((int) (Math.random() * 8));
    } while (team1.equalsIgnoreCase(team2));
    return new Pair<>(team1, team2);
  }
}
