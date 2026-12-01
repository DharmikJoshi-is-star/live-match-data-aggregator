package com.lmda.app.controller.provider;

import com.lmda.app.common.dto.PushDataDto;
import com.lmda.app.constants.ProviderRespStatus;
import com.lmda.app.controller.annotation.ReceiveLiveMatchDataApiDoc;
import com.lmda.app.service.ProviderDataIngestionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/webhook")
@Tag(name = "Provider A Webhook", description = "Push events sent by provider A")
public class LiveMatchWebhookController {

  @Autowired private ProviderDataIngestionService providerDataIngestionService;

  @ReceiveLiveMatchDataApiDoc
  @PostMapping("/live-match-data")
  public ResponseEntity<Map<String, String>> receiveLiveMatchData(
      @RequestBody PushDataDto pushDataDto) {
    log.info("Webhook received from provider A: {}", pushDataDto);

    if (!StringUtils.hasText(pushDataDto.getProvider())
        || !StringUtils.hasText(pushDataDto.getDeliveryId())) {
      return ResponseEntity.badRequest()
          .body(Map.of("error", "provider and deliveryId are required"));
    }

    ProviderRespStatus result = providerDataIngestionService.ingestFromPushProvider(pushDataDto);
    return ResponseEntity.ok(Map.of("status", result.name().toLowerCase()));
  }
}
