package com.lmda.app.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.Objects;

@Builder
public record ScoreData(
    Long matchId,
    String status,
    Integer innings,
    Integer runs,
    Integer wickets,
    String overs,
    String source,
    Instant updatedAt) {

  public static ScoreDataBuilder fromProviderSnapshot(
      Long matchId, com.lmda.app.model.ProviderSnapshot providerSnapshot) {
    ScoreData.ScoreDataBuilder scoreDataBuilder = ScoreData.builder().matchId(matchId);

    if (Objects.nonNull(providerSnapshot)) {
      scoreDataBuilder
          .status(providerSnapshot.getStatus())
          .innings(providerSnapshot.getInnings())
          .runs(providerSnapshot.getRuns())
          .wickets(providerSnapshot.getWickets())
          .overs(providerSnapshot.getOvers())
          .source(providerSnapshot.getId().getProvider())
          .updatedAt(providerSnapshot.getReceivedAt());
    }

    return scoreDataBuilder;
  }
}
