package com.lmda.app.common.dto;

import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PollDataDto implements Cloneable {
  private String team1;
  private String team2;
  private String provider;
  private String providerMatchId;
  private MatchSnapshotDto snapshot;
  private MatchCommentaryDto commentary;

  @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
  private List<MatchCommentaryDto> items;

  @Override
  public PollDataDto clone() {
    try {
      return (PollDataDto) super.clone();
    } catch (CloneNotSupportedException e) {
      throw new AssertionError(e);
    }
  }

  public Optional<MatchSnapshotDto> getSnapshotOpt() {
    return snapshot != null ? Optional.of(this.snapshot) : Optional.empty();
  }

  public Optional<List<MatchCommentaryDto>> getCommentariesOpt() {
    return snapshot != null ? Optional.of(this.items) : Optional.empty();
  }
}
