package com.lmda.app.mock.repository;

import com.lmda.app.common.dto.MatchCommentaryDto;
import com.lmda.app.common.dto.MatchSnapshotDto;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class ProviderBMatchDataRepo {

  private MatchSnapshotDto currentMatchSnapShot = null;
  private final List<MatchCommentaryDto> items = new ArrayList<>();

  public void updateSnapshot(MatchSnapshotDto snapshotDto) {
    this.currentMatchSnapShot = snapshotDto;
  }

  public void addCommentary(MatchCommentaryDto newCommentary) {
    if (newCommentary == null) return;
    this.items.add(newCommentary);
  }

  public MatchSnapshotDto getMatchSnapshot() {
    return this.currentMatchSnapShot;
  }

  public List<MatchCommentaryDto> getCommentary(Instant after) {
    if (after == null) return items;
    return items.stream()
        .filter(matchCommentaryDto -> matchCommentaryDto.getOccurredAt().isAfter(after))
        .collect(Collectors.toList());
  }
}
