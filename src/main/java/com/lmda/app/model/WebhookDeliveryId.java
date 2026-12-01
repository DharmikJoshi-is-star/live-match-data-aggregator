package com.lmda.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.*;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class WebhookDeliveryId implements Serializable {
  private String provider;

  @Column(name = "delivery_id")
  private String deliveryId;
}
