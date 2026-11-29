package com.lmda.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Builder
public class CommentaryId {
  @Column(name = "match_id")
  private Long matchId;

  private String provider;

  @Column(name = "ball_id")
  private String ballId;
}
