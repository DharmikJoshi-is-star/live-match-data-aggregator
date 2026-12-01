package com.lmda.app.controller.match;

import com.lmda.app.dto.*;
import com.lmda.app.service.MatchService;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController("/matches")
@Slf4j
public class CricketMatchController {

  private MatchService matchService;

  @GetMapping
  public ResponseEntity<List<MatchDataLite>> getAllMatches() {
    log.info("Request received to get list of all live matches");
    return ResponseEntity.ok(matchService.getMatchDataLite());
  }

  @GetMapping("/{id}")
  public ResponseEntity<MatchData> getMatchStatus(@PathVariable(value = "id") Long matchId) {
    return ResponseEntity.ok(matchService.getMatchData(matchId));
  }

  @GetMapping("/{id}/score")
  public ResponseEntity<ScoreData> getMatchScore(@PathVariable(value = "id") Long matchId) {
    return ResponseEntity.ok(matchService.getScoreData(matchId));
  }

  @GetMapping("/{id}/commentary")
  public ResponseEntity<CommentaryDetails> getMatchCommentary(
      @PathVariable(value = "id") Long matchId) {
    return ResponseEntity.ok(matchService.getMatchCommentary(matchId));
  }
}
