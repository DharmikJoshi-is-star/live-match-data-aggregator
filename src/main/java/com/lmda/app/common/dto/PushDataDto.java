package com.lmda.app.common.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PushDataDto implements Cloneable {
  private String provider;
  private String deliveryId;
  private Instant occurredAt;
  private String providerMatchId;
  private MatchSnapshotDto snapshot;
  private MatchCommentaryDto commentary;

  @Override
  public PushDataDto clone() {
    try {
      return (PushDataDto) super.clone();
    } catch (CloneNotSupportedException e) {
      throw new AssertionError(e);
    }
  }
}
