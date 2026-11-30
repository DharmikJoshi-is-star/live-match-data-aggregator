package com.lmda.app.mock.repository;

import com.lmda.app.common.dto.MatchCommentaryDto;
import com.lmda.app.common.dto.MatchSnapshotDto;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.lmda.app.common.dto.PollDataDto;
import org.springframework.stereotype.Component;

@Component
public class ProviderBMatchDataRepo {
  private PollDataDto pollDataDto;
  private MatchSnapshotDto currentMatchSnapShot = null;
  private final List<MatchCommentaryDto> items = new ArrayList<>();

  public void updatePollDataDto(PollDataDto pollDataDto) {
    this.pollDataDto = pollDataDto.clone();
  }

  public void updateSnapshot(MatchSnapshotDto snapshotDto) {
    this.currentMatchSnapShot = snapshotDto;
  }

  public void addCommentary(MatchCommentaryDto newCommentary) {
    if (newCommentary == null) return;
    this.items.add(newCommentary);
  }

  public PollDataDto getMatchSnapshot() {
    pollDataDto.setSnapshot(this.currentMatchSnapShot);
    return this.pollDataDto;
  }

  public PollDataDto getCommentary(Instant after) {
    if (after == null) {
      pollDataDto.setItems(items);
    } else {
      pollDataDto.setItems(
          items.stream()
              .filter(matchCommentaryDto -> matchCommentaryDto.getOccurredAt().isAfter(after))
              .collect(Collectors.toList()));
    }
    return pollDataDto;
  }
}
