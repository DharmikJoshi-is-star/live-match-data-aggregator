package com.lmda.app.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.lmda.app.mock.cricketmatch.CricketMatch;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class MatchCommentaryDto {
  private String ballId;
  private Integer sequence;
  private Integer revision;
  private Integer innings;
  private Integer over;
  private Integer ball;
  private String text;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private Instant occurredAt;

  public static MatchCommentaryDto from(
      String ballId,
      Integer sequence,
      Integer revision,
      CricketMatch cricketMatch,
      Instant occurredAt) {
    return new MatchCommentaryDto(
        ballId,
        sequence,
        revision,
        cricketMatch.getInnings(),
        cricketMatch.getCompletedOvers(),
        cricketMatch.getCurrentBall(),
        cricketMatch.getLiveCommentaryText(),
        occurredAt);
  }
}
