package com.lmda.app.service;

import com.lmda.app.common.dto.PollDataDto;
import com.lmda.app.common.dto.PushDataDto;
import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import com.lmda.app.model.Commentary;
import com.lmda.app.model.Match;
import com.lmda.app.model.ProviderSnapshot;
import com.lmda.app.repository.CommentaryRepository;
import com.lmda.app.repository.ProviderSnapshotRepository;
import com.lmda.app.util.ModelDataMapper;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class ProviderDataIngestionService {

  private MatchService matchService;
  private ProviderSnapshotRepository providerSnapshotRepository;
  private CommentaryRepository commentaryRepository;

  @Transactional
  public void ingestFromPushProvider(PushDataDto pushDataDto) {

    Long matchId = matchService.getOrCreateMatch(pushDataDto);

    if (MatchStatus.FINISH.equals(pushDataDto.getSnapshot().getStatus())) {
      Match match = matchService.getMatchById(matchId);
      match.setStatus(MatchStatus.FINISH);
      matchService.save(match);
    }
    if (null != pushDataDto.getSnapshot()) {
      ProviderSnapshot providerSnapshot =
          ModelDataMapper.convertToProviderSnapshot(matchId, pushDataDto);
      providerSnapshotRepository.save(providerSnapshot);
    }

    if (null != pushDataDto.getCommentary()) {
      Commentary commentary = ModelDataMapper.convertToCommentary(matchId, pushDataDto);
      commentaryRepository.save(commentary);
    }
  }

  @Transactional
  public void ingestFromPollProvider(PollDataDto pollDataDto) {

    Long matchId = matchService.getOrCreateMatch(pollDataDto);

    if (null != pollDataDto.getSnapshot()) {
      if (MatchStatus.FINISH.equals(pollDataDto.getSnapshot().getStatus())) {
        Match match = matchService.getMatchById(matchId);
        match.setStatus(MatchStatus.FINISH);
        matchService.save(match);
      }
      ProviderSnapshot providerSnapshot =
          ModelDataMapper.convertToProviderSnapshot(matchId, pollDataDto);
      providerSnapshotRepository.save(providerSnapshot);
    }

    if (null != pollDataDto.getCommentary()) {
      List<Commentary> commentaries = ModelDataMapper.convertToCommentaries(matchId, pollDataDto);
      commentaryRepository.saveAll(commentaries);
    }
  }
}
