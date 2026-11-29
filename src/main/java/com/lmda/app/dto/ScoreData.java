package com.lmda.app.dto;

public record ScoreData(
    String matchId,
    String status,
    int innings,
    int runs,
    int wickets,
    String overs,
    String source,
    String updatedAt) {}
