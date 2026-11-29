package com.lmda.app.controller.provider;

import com.lmda.app.common.dto.PushDataDto;
import com.lmda.app.service.ProviderDataIngestionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/webhook")
public class LiveMatchWebhookController {

  @Autowired private ProviderDataIngestionService providerDataIngestionService;

  @PostMapping("/live-match-data")
  public ResponseEntity<Void> receiveLiveMatchData(@RequestBody PushDataDto pushDataDto) {
    // Handle the incoming live match data here
    log.info("Webhook received from provider A: {}", pushDataDto);
    providerDataIngestionService.ingestFromPushProvider(pushDataDto);
    return ResponseEntity.ok().build();
  }
}
