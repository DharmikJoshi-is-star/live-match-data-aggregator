package com.lmda.app.mock.cricketmatch;

import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import lombok.AllArgsConstructor;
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
    CricketMatch cricketMatch = new CricketMatch(maxOvers);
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
