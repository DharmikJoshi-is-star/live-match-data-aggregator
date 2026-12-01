package com.lmda.app.service;

import com.lmda.app.common.dto.PollDataDto;
import com.lmda.app.common.dto.PushDataDto;
import com.lmda.app.constants.ProviderRespStatus;
import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import com.lmda.app.model.Commentary;
import com.lmda.app.model.ProviderSnapshot;
import com.lmda.app.repository.CommentaryDAO;
import com.lmda.app.repository.ProviderSnapshotRepository;
import com.lmda.app.repository.WebhookDeliveryRepository;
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
  private WebhookDeliveryRepository webhookDeliveryRepository;

  @Transactional
  public ProviderRespStatus ingestFromPushProvider(@NotNull PushDataDto pushDataDto) {

    if (webhookDeliveryRepository.insertIfAbsent(
            pushDataDto.getProvider(), pushDataDto.getDeliveryId())
        == 0) {
      log.info(
          "Duplicate delivery {} from {} ignored",
          pushDataDto.getDeliveryId(),
          pushDataDto.getProvider());
      return ProviderRespStatus.DUPLICATE;
    }

    com.lmda.app.model.Match match = matchService.resolveMatchByPushProvider(pushDataDto);

    pushDataDto
        .getSnapshotOpt()
        .ifPresent(
            snapshotDto -> {
              boolean applied =
                  insertOrUpdateSnapshot(
                      ModelDataMapper.convertToProviderSnapshot(match.getId(), pushDataDto));
              // To sync Match.status with Provider match status (only for a snapshot we kept)
              if (applied) {
                updateMatchStatusToProviderMatchStatus(
                    match, pushDataDto.getProvider(), snapshotDto.getStatus());
              }
            });

    pushDataDto
        .getCommentaryOpt()
        .ifPresent(
            commentary ->
                insertOrUpdateCommentaries(
                    List.of(ModelDataMapper.convertToCommentary(match.getId(), pushDataDto))));

    return ProviderRespStatus.ACKNOWLEDGED;
  }

  @Transactional
  public void ingestFromPollProvider(@NotNull PollDataDto pollDataDto) {

    com.lmda.app.model.Match match = matchService.resolveMatchByPollProvider(pollDataDto);

    pollDataDto
        .getSnapshotOpt()
        .ifPresent(
            snapshotDto -> {
              boolean applied =
                  insertOrUpdateSnapshot(
                      ModelDataMapper.convertToProviderSnapshot(match.getId(), pollDataDto));
              // To sync Match.status with Provider match status (only for a snapshot we kept)
              if (applied) {
                updateMatchStatusToProviderMatchStatus(
                    match, pollDataDto.getProvider(), snapshotDto.getStatus());
              }
            });

    pollDataDto
        .getCommentariesOpt()
        .ifPresent(
            items ->
                insertOrUpdateCommentaries(
                    ModelDataMapper.convertToCommentaries(match.getId(), pollDataDto)));
  }

  private boolean insertOrUpdateSnapshot(ProviderSnapshot providerSnapshot) {
    int isUpdated = providerSnapshotRepository.updateIfNewValue(providerSnapshot);
    log.info(
        "{} the snapshot received by provider {}",
        isUpdated == 1 ? "Applied" : "Ignored (not newer)",
        OM.writeValueAsString(providerSnapshot));
    return isUpdated == 1;
  }

  private void insertOrUpdateCommentaries(List<Commentary> commentaries) {
    int insertedOrUpdatedCommentaries = commentaryDAO.updateBulkOrInsertIfNewValue(commentaries);
    log.info(
        "Modifying {} commentaries in the DB received by provider.", insertedOrUpdatedCommentaries);
  }

  public void updateMatchStatusToProviderMatchStatus(
      com.lmda.app.model.Match match, String provider, MatchStatus providerMatchStatus) {
    // only the provider clients are served from decides the match status
    if (!provider.equals(matchService.getServedProvider(match))) {
      return;
    }
    if (!providerMatchStatus.equals(match.getStatus())) {
      match.setStatus(providerMatchStatus);
      matchService.save(match);
    }
  }
}
