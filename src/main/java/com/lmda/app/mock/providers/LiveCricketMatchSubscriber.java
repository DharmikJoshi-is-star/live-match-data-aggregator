package com.lmda.app.mock.providers;

import com.lmda.app.mock.cricketmatch.CricketMatch;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class LiveCricketMatchSubscriber {

  @EventListener
  @Async
  public void handleMatchUpdateProviderA(CricketMatch currentStatus) {
    System.out.println("PROVIDER A RECEIVED THE EVENT!");
  }

  @EventListener
  @Async
  public void handleMatchUpdateProviderB(CricketMatch currentStatus) {
    System.out.println("PROVIDER B RECEIVED THE EVENT!");
  }
}
