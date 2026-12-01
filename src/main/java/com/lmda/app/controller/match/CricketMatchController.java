package com.lmda.app.controller.match;

import com.lmda.app.constants.Provider;
import com.lmda.app.dto.*;
import com.lmda.app.service.MatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@AllArgsConstructor
@RestController
@Slf4j
@RequestMapping("/matches")
@Tag(
    name = "Client APIs",
    description =
        "Match, score and commentary for clients. By default data comes from the primary provider"
            + " (provider A), if it has no data yet then provider B is used.")
public class CricketMatchController {

  private static final String PROVIDER_PARAM =
      "Optional. Force data from one provider (PROVIDER_A or PROVIDER_B), no fallback is used";

  private MatchService matchService;

  @Operation(summary = "Get all matches", description = "All matches with status and score.")
  @GetMapping
  public ResponseEntity<List<MatchDataLite>> getAllMatches(
      @Parameter(description = PROVIDER_PARAM) @RequestParam(value = "provider", required = false)
          Provider provider) {
    log.info("Request received to get list of all live matches");
    return ResponseEntity.ok(matchService.getMatchDataLite(provider));
  }

  @Operation(
      summary = "Get match details",
      description = "Status, score and provider ids of a match.")
  @GetMapping("/{id}")
  public ResponseEntity<MatchData> getMatchStatus(
      @Parameter(description = "Match id (from GET /matches)") @PathVariable(value = "id")
          Long matchId,
      @Parameter(description = PROVIDER_PARAM) @RequestParam(value = "provider", required = false)
          Provider provider) {
    log.info("Request received to get match details by id {}", matchId);
    return ResponseEntity.ok(matchService.getMatchData(matchId, provider));
  }

  @Operation(
      summary = "Get match score",
      description = "Current status, innings, runs, wickets and overs.")
  @GetMapping("/{id}/score")
  public ResponseEntity<ScoreData> getMatchScore(
      @Parameter(description = "Match id (from GET /matches)") @PathVariable(value = "id")
          Long matchId,
      @Parameter(description = PROVIDER_PARAM) @RequestParam(value = "provider", required = false)
          Provider provider) {
    log.info("Request received to get match score by id {}", matchId);
    return ResponseEntity.ok(matchService.getScoreData(matchId, provider));
  }

  @Operation(
      summary = "Get match commentary",
      description =
          "One entry per ball with the latest revision text, ordered by sequence. Default is all"
              + " balls in ASC order.")
  @GetMapping("/{id}/commentary")
  public ResponseEntity<CommentaryDetails> getMatchCommentary(
      @Parameter(description = "Match id (from GET /matches)") @PathVariable(value = "id")
          Long matchId,
      @Parameter(description = "Optional. Only the latest N balls")
          @RequestParam(value = "lastN", required = false)
          Integer lastN,
      @Parameter(description = "Optional. ASC (default) or DESC")
          @RequestParam(value = "sortDirection", required = false)
          Sort.Direction direction,
      @Parameter(description = PROVIDER_PARAM) @RequestParam(value = "provider", required = false)
          Provider provider) {
    log.info("Request received to get match commentaries by id {}", matchId);
    return ResponseEntity.ok(matchService.getMatchCommentary(matchId, lastN, direction, provider));
  }
}
