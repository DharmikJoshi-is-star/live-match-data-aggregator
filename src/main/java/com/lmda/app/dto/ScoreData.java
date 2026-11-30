package com.lmda.app.dto;

import lombok.Builder;

import java.time.Instant;

@Builder
public record ScoreData(
    Long matchId,
    String status,
    Integer innings,
    Integer runs,
    Integer wickets,
    String overs,
    String source,
    Instant updatedAt) {}
