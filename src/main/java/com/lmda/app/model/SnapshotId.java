package com.lmda.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
public class SnapshotId {
  @Column(name = "match_id")
  private Long matchId;

  private String provider;
}
