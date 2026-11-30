package com.lmda.app.mock.providers;

import com.lmda.app.mock.cricketmatch.CricketMatch;
import com.lmda.app.mock.providers.constant.RevisionType;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.NonNull;

public abstract class MatchDataProvider {

  protected final String providerId;
  protected Random randomInstance = new Random();
  protected boolean toggleDataHoldAndRevision = true;
  protected RevisionType revisionType = RevisionType.SNAPSHOT;
  protected boolean triggerRevision = false;

  protected AtomicInteger deliverId = new AtomicInteger(0);
  protected int sequence = 0;

  public MatchDataProvider(@NonNull String providerId) {
    this.providerId = providerId;
  }

  abstract void consume(CricketMatch currentStatus);

  protected String updateAndGetDeliveryId() {
    deliverId.addAndGet(1);
    return "d" + 1000 + deliverId.get();
  }
}
