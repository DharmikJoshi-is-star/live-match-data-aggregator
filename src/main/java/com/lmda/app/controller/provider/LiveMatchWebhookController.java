package com.lmda.app.controller.provider;

import com.lmda.app.common.dto.PushDataDto;
import com.lmda.app.mock.repository.ProviderBMatchDataRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/data-aggregator/webhook")
public class LiveMatchWebhookController {

  @Autowired ProviderBMatchDataRepo providerBMatchDataRepo;

  @PostMapping("/live-match-data")
  public ResponseEntity<Void> receiveLiveMatchData(@RequestBody PushDataDto pushDataDto) {
    // Handle the incoming live match data here
    log.info("Webhook received from provider A: {}", pushDataDto);
    return ResponseEntity.ok().build();
  }
}
