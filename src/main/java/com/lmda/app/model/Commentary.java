package com.lmda.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "commentary")
@Getter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class Commentary {
  @EmbeddedId private CommentaryId id;
  private Integer sequence;
  private Integer revision;
  private Integer innings;

  @Column(name = "over_no")
  private Integer overNo;

  @Column(name = "ball_no")
  private Integer ballNo;

  private String text;

  @Column(name = "occurred_at")
  private Instant occurredAt;

  @Column(name = "provider_timestamp")
  private Instant providerTimestamp;
}
