package com.lmda.app.common.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PollDataDto implements Cloneable {
  private String team1;
  private String team2;
  private String provider;
  private String providerMatchId;
  private MatchSnapshotDto snapshot;
  private MatchCommentaryDto commentary;
  private List<MatchCommentaryDto> items;

  @Override
  public PollDataDto clone() {
    try {
      return (PollDataDto) super.clone();
    } catch (CloneNotSupportedException e) {
      throw new AssertionError(e);
    }
  }
}
