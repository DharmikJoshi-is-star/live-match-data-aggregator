package com.lmda.app.mock.repository;

import com.lmda.app.common.dto.MatchCommentaryDto;
import com.lmda.app.common.dto.MatchSnapshotDto;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import com.lmda.app.common.dto.PollDataDto;
import org.springframework.stereotype.Component;

@Component
public class ProviderBMatchDataRepo {

  Map<String, PollDataDto> pollDataDtoMap = new HashMap<>();
  Map<String, MatchSnapshotDto> currentMatchSnapShotMap = new HashMap<>();
  Map<String, List<MatchCommentaryDto>> itemsMap = new HashMap<>();

  public void updatePollDataDto(String providerMatchId, PollDataDto pollDataDto) {
    pollDataDtoMap.put(providerMatchId, pollDataDto);
  }

  public void updateSnapshot(String providerMatchId, MatchSnapshotDto snapshotDto) {
    currentMatchSnapShotMap.put(providerMatchId, snapshotDto);
  }

  public void addCommentary(String providerMatchId, MatchCommentaryDto newCommentary) {
    if (newCommentary == null) return;
    if (!itemsMap.containsKey(providerMatchId)) {
      itemsMap.put(providerMatchId, new ArrayList<>());
    }
    itemsMap.get(providerMatchId).add(newCommentary);
  }

  public PollDataDto getMatchSnapshot(String providerMatchId) {
    PollDataDto pollDataDto = pollDataDtoMap.get(providerMatchId);
    pollDataDto.setSnapshot(currentMatchSnapShotMap.get(providerMatchId));
    return pollDataDto;
  }

  public PollDataDto getCommentary(String providerMatchId, Instant after) {
    PollDataDto pollDataDto = pollDataDtoMap.get(providerMatchId);
    if (after == null) {
      pollDataDto.setItems(itemsMap.get(providerMatchId));
    } else {
      pollDataDto.setItems(
          itemsMap.get(providerMatchId).stream()
              .filter(matchCommentaryDto -> matchCommentaryDto.getOccurredAt().isAfter(after))
              .collect(Collectors.toList()));
    }
    return pollDataDto;
  }

  public Set<String> getAllMatchIds() {
    return pollDataDtoMap.keySet();
  }
}
