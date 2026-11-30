package com.lmda.app.mock.providers;

import com.lmda.app.mock.cricketmatch.CricketMatch;
import com.lmda.app.mock.providers.helper.ProviderDataHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class LiveCricketMatchSubscriber {

  @Autowired private List<MatchDataProvider> matchDataProviders;
  private Random randomlyProviderMissingEvent = new Random();
  boolean toggle = true;

  public LiveCricketMatchSubscriber(List<MatchDataProvider> matchDataProviders) {
    this.matchDataProviders = matchDataProviders;
  }

  @EventListener
  public void handleMatchUpdateProviderA(CricketMatch currentStatus) {
    List<MatchDataProvider> providers = new ArrayList<>(matchDataProviders);
    if (ProviderDataHelper.getRandomFlag(randomlyProviderMissingEvent)) {
      if (toggle) {
        providers.remove(0);
      } else {
        providers.remove(1);
      }
      toggle = !toggle;
    }
    providers.parallelStream()
        .forEach(matchDataProvider -> matchDataProvider.consume(currentStatus));
  }
}
