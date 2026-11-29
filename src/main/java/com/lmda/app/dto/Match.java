package com.lmda.app.dto;

public record Match(String id, String status, Score score, String source)
    implements MatchInterface {}
