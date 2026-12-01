package com.lmda.app.util;

import com.lmda.app.common.dto.PollDataDto;
import com.lmda.app.common.dto.PushDataDto;
import com.lmda.app.model.Commentary;
import com.lmda.app.model.CommentaryId;
import com.lmda.app.model.ProviderSnapshot;
import com.lmda.app.model.SnapshotId;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModelDataMapper {
  public static ProviderSnapshot convertToProviderSnapshot(Long matchId, PushDataDto pushDataDto) {
    return ProviderSnapshot.builder()
        .id(SnapshotId.builder().matchId(matchId).provider(pushDataDto.getProvider()).build())
        .runs(pushDataDto.getSnapshot().getRuns())
        .overs(String.format("%.1f", pushDataDto.getSnapshot().getOvers()))
        .innings(pushDataDto.getSnapshot().getInnings())
        .status(pushDataDto.getSnapshot().getStatus().name())
        .receivedAt(Instant.now())
        .wickets(pushDataDto.getSnapshot().getWickets())
        .providerTimestamp(pushDataDto.getSnapshot().getAsOf())
        .revision(pushDataDto.getSnapshot().getRevision())
        .sequence(pushDataDto.getSnapshot().getSequence())
        .source(pushDataDto.getProvider())
        .build();
  }

  public static ProviderSnapshot convertToProviderSnapshot(Long matchId, PollDataDto pollDataDto) {
    return ProviderSnapshot.builder()
        .id(SnapshotId.builder().matchId(matchId).provider(pollDataDto.getProvider()).build())
        .runs(pollDataDto.getSnapshot().getRuns())
        .overs(String.format("%.1f", pollDataDto.getSnapshot().getOvers()))
        .innings(pollDataDto.getSnapshot().getInnings())
        .status(pollDataDto.getSnapshot().getStatus().name())
        .receivedAt(Instant.now())
        .wickets(pollDataDto.getSnapshot().getWickets())
        .providerTimestamp(pollDataDto.getSnapshot().getAsOf())
        .revision(pollDataDto.getSnapshot().getRevision())
        .sequence(pollDataDto.getSnapshot().getSequence())
        .source(pollDataDto.getProvider())
        .build();
  }

  public static Commentary convertToCommentary(Long matchId, PushDataDto pushDataDto) {
    return Commentary.builder()
        .id(
            CommentaryId.builder()
                .provider(pushDataDto.getProvider())
                .ballId(pushDataDto.getCommentary().getBallId())
                .matchId(matchId)
                .build())
        .overNo(
            null != pushDataDto.getCommentary().getOver()
                ? pushDataDto.getCommentary().getOver().intValue()
                : 0)
        .ballNo(pushDataDto.getCommentary().getBall())
        .innings(pushDataDto.getCommentary().getInnings())
        .occurredAt(Instant.now())
        .providerTimestamp(pushDataDto.getCommentary().getOccurredAt())
        .revision(pushDataDto.getCommentary().getRevision())
        .sequence(pushDataDto.getCommentary().getSequence())
        .text(pushDataDto.getCommentary().getText())
        .build();
  }

  public static List<Commentary> convertToCommentaries(Long matchId, PollDataDto pollDataDto) {
    return null != pollDataDto.getItems()
        ? pollDataDto.getItems().stream()
            .map(
                item ->
                    Commentary.builder()
                        .id(
                            CommentaryId.builder()
                                .provider(pollDataDto.getProvider())
                                .ballId(item.getBallId())
                                .matchId(matchId)
                                .build())
                        .overNo(item.getOver().intValue())
                        .ballNo(item.getBall())
                        .innings(item.getInnings())
                        .occurredAt(Instant.now())
                        .providerTimestamp(item.getOccurredAt())
                        .revision(item.getRevision())
                        .sequence(item.getSequence())
                        .text(item.getText())
                        .build())
            .collect(Collectors.toList())
        : new ArrayList<>();
  }
}
