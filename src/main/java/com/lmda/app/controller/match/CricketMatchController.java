package com.lmda.app.controller.match;

import com.lmda.app.dto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("/matches")
public class CricketMatchController {

  @GetMapping
  public ResponseEntity<List<MatchDataLite>> getAllMatches() {
    List<MatchDataLite> matchDatumLites = List.of();
    return ResponseEntity.ok(matchDatumLites);
  }

  @GetMapping("/{id}")
  public ResponseEntity<MatchDataLite> getMatchStatus(
      @PathVariable(value = "id") String providerMatchId) {
    return null;
  }

  @GetMapping("/{id}/score")
  public ResponseEntity<ScoreData> getMatchScore(
      @PathVariable(value = "id") String providerMatchId) {
    return null;
  }

  @GetMapping("/{id}/commentary")
  public ResponseEntity<CommentaryDetails> getMatchCommentary(
      @PathVariable(value = "id") String providerMatchId) {
    return null;
  }
}
