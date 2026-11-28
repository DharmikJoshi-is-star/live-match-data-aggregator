package com.lmda.app.controller.provider;

import com.lmda.app.common.dto.PushDataDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/data-aggregator/webhook")
public class LiveMatchWebhookController {

  @PostMapping("/live-match-data")
  public ResponseEntity<Void> receiveLiveMatchData(@RequestBody PushDataDto pushDataDto) {
    // Handle the incoming live match data here
    return ResponseEntity.ok().build();
  }
}
