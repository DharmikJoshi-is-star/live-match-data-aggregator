package com.lmda.app.repository;

import com.lmda.app.model.WebhookDelivery;
import com.lmda.app.model.WebhookDeliveryId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WebhookDeliveryRepository
    extends JpaRepository<WebhookDelivery, WebhookDeliveryId> {

  @Modifying
  @Query(
      value =
          """
      INSERT INTO webhook_deliveries (provider, delivery_id, received_at)
      VALUES (:provider, :deliveryId, now())
      ON CONFLICT (provider, delivery_id) DO NOTHING
      """,
      nativeQuery = true)
  int insertIfAbsent(@Param("provider") String provider, @Param("deliveryId") String deliveryId);
}
