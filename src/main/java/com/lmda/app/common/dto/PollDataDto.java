package com.lmda.app.common.dto;

import java.util.List;

public record PollDataDto(
        String provider, String providerMatchId, MatchSnapshotDto snapshot, List<MatchCommentaryDto> items) {}
