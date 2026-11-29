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
public class ProviderMatchMapId {
  private String provider;

  @Column(name = "provider_match_id")
  private String providerMatchId;
}
