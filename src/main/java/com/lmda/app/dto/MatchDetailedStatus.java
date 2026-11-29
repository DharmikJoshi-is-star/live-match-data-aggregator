package com.lmda.app.dto;

import java.time.Instant;
import java.util.Map;

public record MatchDetailedStatus(
    String id,
    String status,
    Score score,
    String source,
    Instant lastUpdatedAt,
    Map<String, String> providers)
    implements MatchInterface {}
