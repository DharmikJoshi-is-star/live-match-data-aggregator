package com.lmda.app.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.lmda.app.mock.cricketmatch.CricketMatch;
import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MatchSnapshotDto {

  private Integer sequence;
  private Integer revision;
  private MatchStatus status;
  private Integer innings;
  private Integer runs;
  private Integer wickets;
  private String overs;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  Instant asOf;

  public static MatchSnapshotDto from(
      int sequence, int revision, CricketMatch cricketMatch, Instant asOf) {
    return new MatchSnapshotDto(
        sequence,
        revision,
        cricketMatch.getStatus(),
        cricketMatch.getInnings(),
        cricketMatch.getTotalRuns(),
        cricketMatch.getWickets(),
        cricketMatch.getCompletedOvers() + "." + cricketMatch.getCurrentBall(),
        asOf);
  }
}
