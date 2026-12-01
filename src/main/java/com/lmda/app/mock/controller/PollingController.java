package com.lmda.app.mock.controller;

import com.lmda.app.common.dto.PollDataDto;
import com.lmda.app.mock.repository.ProviderBMatchDataRepo;
import io.micrometer.common.util.StringUtils;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/provider/matches")
public class PollingController {

  @Autowired private ProviderBMatchDataRepo providerBMatchDataRepo;

  @GetMapping
  public ResponseEntity<?> getListOfMatchProviderIds() {
    log.info("Request received to get list of matches");
    return ResponseEntity.ok(providerBMatchDataRepo.getAllMatchIds());
  }

  @GetMapping("/{id}/score")
  public ResponseEntity<?> getMatchScore(@PathVariable(value = "id") String providerMatchId) {

    log.info("Request received to get match score by provider match id: {}", providerMatchId);
    return ResponseEntity.ok(providerBMatchDataRepo.getMatchSnapshot(providerMatchId));
  }

  @GetMapping("/{id}/commentary")
  public ResponseEntity<?> getMatchCommentary(
      @PathVariable(value = "id") String providerMatchId,
      @RequestParam(required = false) String lastCommentaryAt) {

    log.info(
        "Request received to get match commentary by provider match id: {} and timestamp: {}",
        providerMatchId,
        lastCommentaryAt);

    PollDataDto pollDataDto =
        providerBMatchDataRepo.getCommentary(
            providerMatchId,
            StringUtils.isBlank(lastCommentaryAt) ? null : Instant.parse(lastCommentaryAt));

    return ResponseEntity.ok(pollDataDto);
  }
}
