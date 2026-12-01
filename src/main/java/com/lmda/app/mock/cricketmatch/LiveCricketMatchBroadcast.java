package com.lmda.app.mock.cricketmatch;

import com.lmda.app.mock.cricketmatch.helper.MatchHelper;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@ConditionalOnProperty(name = "mock.generator.enabled", havingValue = "true", matchIfMissing = true)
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

    List<CricketMatch> cricketMatches =
        List.of(
            new CricketMatch("match-" + new Random().hashCode() + "-" + 1, "IND", "PAK", maxOvers),
            new CricketMatch("match-" + new Random().hashCode() + "-" + 2, "AUS", "ENG", maxOvers),
            new CricketMatch("match-" + new Random().hashCode() + "-" + 3, "NZ", "SA", maxOvers),
            new CricketMatch("match-" + new Random().hashCode() + "-" + 4, "WI", "SL", maxOvers));

    ExecutorService pool = Executors.newFixedThreadPool(cricketMatches.size());
    cricketMatches.forEach(
        m ->
            pool.submit(
                () -> {
                  try {
                    playMatch(m);
                  } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                  }
                }));
    pool.shutdown();
  }

  public void playMatch(CricketMatch cricketMatch) throws InterruptedException {
    // Match Scheduled
    cricketMatch.scheduled();
    publishLiveCricketMatchUpdates(cricketMatch);

    // Match Started
    cricketMatch.start();
    publishLiveCricketMatchUpdates(cricketMatch);

    while (!cricketMatch.isMatchOver()) {
      if (MatchHelper.isMatchAbandoned()) {
        cricketMatch.abandon();
        publishLiveCricketMatchUpdates(cricketMatch);
        break;
      }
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
