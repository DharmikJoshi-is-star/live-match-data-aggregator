package com.lmda.app.dto;

import com.lmda.app.model.Match;
import com.lmda.app.model.ProviderSnapshot;
import lombok.Builder;

import java.util.Objects;

@Builder
public record MatchDataLite(
    Long id,
    String name,
    String status,
    String message,
    ScoreDataLite scoreDataLite,
    String source) {

  public static MatchDataLiteBuilder from(Match match, ProviderSnapshot snapshot) {
    MatchDataLite.MatchDataLiteBuilder matchDataLiteBuilder =
        MatchDataLite.builder()
            .id(match.getId())
            .name(match.getName())
            .source(match.getPrimaryProvider())
            .status(match.getStatus().name());

    if (Objects.nonNull(snapshot)) {
      matchDataLiteBuilder.status(snapshot.getStatus()).source(snapshot.getId().getProvider());
      matchDataLiteBuilder.scoreDataLite(
          ScoreDataLite.builder()
              .runs(snapshot.getRuns())
              .overs(snapshot.getOvers())
              .innings(snapshot.getInnings())
              .wickets(snapshot.getWickets())
              .build());
    } else {
      matchDataLiteBuilder.message("Score not available!");
    }
    return matchDataLiteBuilder;
  }
}
