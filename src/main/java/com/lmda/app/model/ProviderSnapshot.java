package com.lmda.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "provider_snapshot")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProviderSnapshot {
  @EmbeddedId private SnapshotId id;
  private Integer sequence;
  private Integer revision;
  private String status;
  private Integer innings;
  private Integer runs;
  private Integer wickets;
  private String overs;

  @Column(name = "received_at")
  private Instant receivedAt;

  @Column(name = "provider_timestamp")
  private Instant providerTimestamp;

  private String source;
}
