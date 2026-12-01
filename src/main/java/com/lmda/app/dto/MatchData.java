package com.lmda.app.dto;

import com.lmda.app.model.Match;
import com.lmda.app.model.ProviderSnapshot;
import java.time.Instant;
import java.util.Objects;
import lombok.Builder;

@Builder
public record MatchData(
    Long id,
    String name,
    String status,
    ScoreDataLite scoreDataLite,
    String source,
    Instant lastUpdatedAt,
    String message) {

  public static MatchDataBuilder from(Match match, ProviderSnapshot snapshot) {
    MatchData.MatchDataBuilder matchDataBuilder =
        MatchData.builder()
            .id(match.getId())
            .name(match.getName())
            .status(match.getStatus().name());
    if (Objects.nonNull(snapshot)) {
      matchDataBuilder
          .status(snapshot.getStatus())
          .source(snapshot.getId().getProvider())
          .lastUpdatedAt(snapshot.getReceivedAt())
          .scoreDataLite(
              ScoreDataLite.builder()
                  .runs(snapshot.getRuns())
                  .overs(snapshot.getOvers())
                  .innings(snapshot.getInnings())
                  .wickets(snapshot.getWickets())
                  .build());
    } else {
      matchDataBuilder.message("Score not available!");
    }
    return matchDataBuilder;
  }
}
