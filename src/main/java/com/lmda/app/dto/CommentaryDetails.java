package com.lmda.app.dto;

import java.time.Instant;
import java.util.List;

public record CommentaryDetails(String matchId, String source, List<CommentaryItems> items) {

  static record CommentaryItems(
      String ballId,
      String sequence,
      String revision,
      String innings,
      String over,
      String ball,
      String text,
      Instant occurredAt) {}
}
