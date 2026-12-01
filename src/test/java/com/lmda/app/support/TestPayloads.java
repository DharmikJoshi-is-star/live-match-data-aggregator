package com.lmda.app.support;

import com.lmda.app.common.dto.MatchCommentaryDto;
import com.lmda.app.common.dto.MatchSnapshotDto;
import com.lmda.app.common.dto.PollDataDto;
import com.lmda.app.common.dto.PushDataDto;
import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import java.time.Instant;
import java.util.List;

public final class TestPayloads {

  public static final String TEAM_1 = "TESTA";
  public static final String TEAM_2 = "TESTB";
  public static final String PROVIDER_A = "provider-a";
  public static final String PROVIDER_B = "provider-b";
  public static final String A_MATCH_ID = "a-match-1001";
  public static final String B_MATCH_ID = "b-match-1001";

  private TestPayloads() {}

  public static MatchSnapshotDto snapshot(
      int sequence, int revision, int runs, int wickets, String overs) {
    return snapshot(sequence, revision, runs, wickets, overs, null);
  }

  public static MatchSnapshotDto snapshot(
      int sequence, int revision, int runs, int wickets, String overs, Instant asOf) {
    return new MatchSnapshotDto(
        sequence, revision, MatchStatus.LIVE, 1, runs, wickets, overs, asOf);
  }

  public static MatchSnapshotDto snapshot(
      int sequence, int revision, MatchStatus status, int runs, int wickets, String overs) {
    return new MatchSnapshotDto(sequence, revision, status, 1, runs, wickets, overs, null);
  }

  public static MatchCommentaryDto ball(String ballId, int sequence, int revision, String text) {
    return new MatchCommentaryDto(ballId, sequence, revision, 1, 0, sequence, text, null);
  }

  public static PushDataDto push(
      String deliveryId, MatchSnapshotDto snapshot, MatchCommentaryDto commentary) {
    return PushDataDto.builder()
        .team1(TEAM_1)
        .team2(TEAM_2)
        .provider(PROVIDER_A)
        .deliveryId(deliveryId)
        .occurredAt(Instant.parse("2026-10-22T14:03:11Z"))
        .providerMatchId(A_MATCH_ID)
        .snapshot(snapshot)
        .commentary(commentary)
        .build();
  }

  public static PollDataDto scorePoll(MatchSnapshotDto snapshot) {
    return PollDataDto.builder()
        .team1(TEAM_1)
        .team2(TEAM_2)
        .provider(PROVIDER_B)
        .providerMatchId(B_MATCH_ID)
        .snapshot(snapshot)
        .build();
  }

  public static PollDataDto commentaryPoll(MatchCommentaryDto... items) {
    return PollDataDto.builder()
        .team1(TEAM_1)
        .team2(TEAM_2)
        .provider(PROVIDER_B)
        .providerMatchId(B_MATCH_ID)
        .items(List.of(items))
        .build();
  }
}
