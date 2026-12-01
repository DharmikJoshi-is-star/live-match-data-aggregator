package com.lmda.app.controller.match;

import com.lmda.app.constants.Provider;
import com.lmda.app.dto.*;
import com.lmda.app.service.MatchService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController("/matches")
@Slf4j
public class CricketMatchController {

  private MatchService matchService;

  @GetMapping
  public ResponseEntity<?> getAllMatches(
      @RequestParam(value = "provider", required = false) Provider provider) {
    log.info("Request received to get list of all live matches");
    return ResponseEntity.ok(matchService.getMatchDataLite(provider));
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getMatchStatus(
      @PathVariable(value = "id") Long matchId,
      @RequestParam(value = "provider", required = false) Provider provider) {
    log.info("Request received to get match details by id {}", matchId);
    return ResponseEntity.ok(matchService.getMatchData(matchId, provider));
  }

  @GetMapping("/{id}/score")
  public ResponseEntity<?> getMatchScore(
      @PathVariable(value = "id") Long matchId,
      @RequestParam(value = "provider", required = false) Provider provider) {
    log.info("Request received to get match score by id {}", matchId);
    return ResponseEntity.ok(matchService.getScoreData(matchId, provider));
  }

  @GetMapping("/{id}/commentary")
  public ResponseEntity<?> getMatchCommentary(
      @PathVariable(value = "id") Long matchId,
      @RequestParam(value = "lastN", required = false) Integer lastN,
      @RequestParam(value = "sortDirection", required = false) Sort.Direction direction,
      @RequestParam(value = "provider", required = false) Provider provider) {
    log.info("Request received to get match commentaries by id {}", matchId);
    return ResponseEntity.ok(matchService.getMatchCommentary(matchId, lastN, direction, provider));
  }
}
