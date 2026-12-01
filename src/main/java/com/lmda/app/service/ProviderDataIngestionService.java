package com.lmda.app.service;

import com.lmda.app.common.dto.PollDataDto;
import com.lmda.app.common.dto.PushDataDto;
import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import com.lmda.app.model.Commentary;
import com.lmda.app.model.ProviderSnapshot;
import com.lmda.app.repository.CommentaryDAO;
import com.lmda.app.repository.ProviderSnapshotRepository;
import com.lmda.app.util.ModelDataMapper;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import tools.jackson.databind.ObjectMapper;

@Service
@AllArgsConstructor
@Slf4j
@Validated
public class ProviderDataIngestionService {

  private ObjectMapper OM;
  private MatchService matchService;
  private ProviderSnapshotRepository providerSnapshotRepository;
  private CommentaryDAO commentaryDAO;

  @Transactional
  public void ingestFromPushProvider(@NotNull PushDataDto pushDataDto) {

    com.lmda.app.model.Match match = matchService.resolveMatchByPushProvider(pushDataDto);

    // To sync Match.status with Provider match status
    pushDataDto
        .getSnapshotOpt()
        .ifPresent(
            snapshotDto -> updateMatchStatusToProviderMatchStatus(match, snapshotDto.getStatus()));

    pushDataDto
        .getSnapshotOpt()
        .ifPresent(
            snapshot ->
                insertOrUpdateSnapshot(
                    ModelDataMapper.convertToProviderSnapshot(match.getId(), pushDataDto)));

    pushDataDto
        .getCommentaryOpt()
        .ifPresent(
            commentary ->
                insertOrUpdateCommentaries(
                    List.of(ModelDataMapper.convertToCommentary(match.getId(), pushDataDto))));
  }

  @Transactional
  public void ingestFromPollProvider(@NotNull PollDataDto pollDataDto) {

    com.lmda.app.model.Match match = matchService.resolveMatchByPollProvider(pollDataDto);

    // To sync Match.status with Provider match status
    pollDataDto
        .getSnapshotOpt()
        .ifPresent(
            snapshotDto -> updateMatchStatusToProviderMatchStatus(match, snapshotDto.getStatus()));

    pollDataDto
        .getSnapshotOpt()
        .ifPresent(
            snapshotDto ->
                insertOrUpdateSnapshot(
                    ModelDataMapper.convertToProviderSnapshot(match.getId(), pollDataDto)));

    pollDataDto
        .getCommentariesOpt()
        .ifPresent(
            items ->
                insertOrUpdateCommentaries(
                    ModelDataMapper.convertToCommentaries(match.getId(), pollDataDto)));
  }

  private void insertOrUpdateSnapshot(ProviderSnapshot providerSnapshot) {
    int isUpdated = providerSnapshotRepository.updateIfNewValue(providerSnapshot);
    log.info(
        "{} the snapshot received by poll provider {}",
        isUpdated == 1 ? "Updating" : "Inserting",
        OM.writeValueAsString(providerSnapshot));
  }

  private void insertOrUpdateCommentaries(List<Commentary> commentaries) {
    int insertedOrUpdatedCommentaries = commentaryDAO.updateBulkOrInsertIfNewValue(commentaries);
    log.info(
        "Modifying {} commentaries in the DB received by poll provider.",
        insertedOrUpdatedCommentaries);
  }

  public void updateMatchStatusToProviderMatchStatus(
      com.lmda.app.model.Match match, MatchStatus providerMatchStatus) {
    if (!providerMatchStatus.equals(match.getStatus())) {
      match.setStatus(providerMatchStatus);
      matchService.save(match);
    }
  }
}
