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

      PushDataDto copy = (PushDataDto) super.clone();
      if (snapshot != null) {
        copy.snapshot =
            new MatchSnapshotDto(
                snapshot.getSequence(),
                snapshot.getRevision(),
                snapshot.getStatus(),
                snapshot.getInnings(),
                snapshot.getRuns(),
                snapshot.getWickets(),
                snapshot.getOvers(),
                snapshot.getAsOf());
      }
      if (commentary != null) {
        copy.commentary =
            new MatchCommentaryDto(
                commentary.getBallId(),
                commentary.getSequence(),
                commentary.getRevision(),
                commentary.getInnings(),
                commentary.getOver(),
                commentary.getBall(),
                commentary.getText(),
                commentary.getOccurredAt());
      }
      return copy;
    } catch (CloneNotSupportedException e) {
      throw new AssertionError(e);
    }
  }

  public Optional<MatchSnapshotDto> getSnapshotOpt() {
    return snapshot != null ? Optional.of(this.snapshot) : Optional.empty();
  }

  public Optional<MatchCommentaryDto> getCommentaryOpt() {
    return commentary != null ? Optional.of(this.commentary) : Optional.empty();
  }
}
