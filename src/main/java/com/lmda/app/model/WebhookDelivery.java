package com.lmda.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "webhook_deliveries")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class WebhookDelivery {
  @EmbeddedId private WebhookDeliveryId id;

  @Column(name = "received_at")
  private Instant receivedAt;
}
