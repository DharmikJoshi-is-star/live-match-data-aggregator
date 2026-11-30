package com.lmda.app.dto;

import lombok.Builder;

@Builder
public record MatchDataLite(
    Long id, String name, String status, ScoreDataLite scoreDataLite, String source) {}
