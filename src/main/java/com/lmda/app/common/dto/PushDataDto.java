package com.lmda.app.common.dto;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class PushDataDto implements Cloneable {
  private String team1;
  private String team2;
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

  public Optional<MatchSnapshotDto> getSnapshotOpt() {
    return snapshot != null ? Optional.of(this.snapshot) : Optional.empty();
  }

  public Optional<MatchCommentaryDto> getCommentaryOpt() {
    return snapshot != null ? Optional.of(this.commentary) : Optional.empty();
  }
}
