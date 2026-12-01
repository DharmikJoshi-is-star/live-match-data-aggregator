package com.lmda.app.mock.controller;

import com.lmda.app.common.dto.PollDataDto;
import com.lmda.app.mock.repository.ProviderBMatchDataRepo;
import io.micrometer.common.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/provider/matches")
@Tag(
    name = "Provider B Mock",
    description = "Mock poll provider. Our app polls these APIs, clients should not use them")
public class PollingController {

  @Autowired private ProviderBMatchDataRepo providerBMatchDataRepo;

  @Operation(summary = "List provider B match ids")
  @GetMapping
  public ResponseEntity<?> getListOfMatchProviderIds() {
    log.info("Request received to get list of matches");
    return ResponseEntity.ok(providerBMatchDataRepo.getAllMatchIds());
  }

  @Operation(summary = "Current score snapshot of a provider B match")
  @GetMapping("/{id}/score")
  public ResponseEntity<?> getMatchScore(
      @Parameter(description = "Provider B match id, e.g. b-match-...") @PathVariable(value = "id")
          String providerMatchId) {

    log.info("Request received to get match score by provider match id: {}", providerMatchId);
    return ResponseEntity.ok(providerBMatchDataRepo.getMatchSnapshot(providerMatchId));
  }

  @Operation(summary = "Full commentary list of a provider B match")
  @GetMapping("/{id}/commentary")
  public ResponseEntity<?> getMatchCommentary(
      @Parameter(description = "Provider B match id, e.g. b-match-...") @PathVariable(value = "id")
          String providerMatchId,
      @Parameter(description = "Optional. Only items after this time (not used by our poller)")
          @RequestParam(required = false)
          String lastCommentaryAt) {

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
