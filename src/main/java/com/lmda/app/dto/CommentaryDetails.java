package com.lmda.app.dto;

import com.lmda.app.model.Commentary;
import lombok.Builder;

import java.time.Instant;
import java.util.List;

@Builder
public record CommentaryDetails(Long matchId, String source, List<CommentaryItem> items) {

  @Builder
  public record CommentaryItem(
      String ballId,
      Integer sequence,
      Integer revision,
      Integer innings,
      Integer over,
      Integer ball,
      String text,
      Instant occurredAt) {

    public static CommentaryItem fromCommentary(Commentary commentary) {
      return CommentaryItem.builder()
          .ballId(commentary.getId().getBallId())
          .sequence(commentary.getSequence())
          .revision(commentary.getRevision())
          .innings(commentary.getInnings())
          .over(commentary.getOverNo())
          .ball(commentary.getBallNo())
          .text(commentary.getText())
          .occurredAt(commentary.getOccurredAt())
          .build();
    }
  }
}
