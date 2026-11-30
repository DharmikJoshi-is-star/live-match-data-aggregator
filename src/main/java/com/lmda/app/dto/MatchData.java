package com.lmda.app.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.Map;

@Builder
public record MatchData(
    Long id,
    String name,
    String status,
    ScoreDataLite scoreDataLite,
    String source,
    Instant lastUpdatedAt,
    Map<String, String> providers) {}
