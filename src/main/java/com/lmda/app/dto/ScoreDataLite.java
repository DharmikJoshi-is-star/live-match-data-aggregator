package com.lmda.app.dto;

import lombok.Builder;

@Builder
public record ScoreDataLite(int innings, int runs, int wickets, String overs) {}
