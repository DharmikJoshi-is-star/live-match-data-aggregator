package com.lmda.app.dto;

import java.time.Instant;
import java.util.Map;

public record MatchData(
    String id,
    String status,
    ScoreDataLite scoreDataLite,
    String source,
    Instant lastUpdatedAt,
    Map<String, String> providers) {}
