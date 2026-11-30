package com.lmda.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "provider_match_map")
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ProviderMatchMap {
  @EmbeddedId private ProviderMatchMapId id;

  @Column(name = "match_id")
  private Long matchId;
}
