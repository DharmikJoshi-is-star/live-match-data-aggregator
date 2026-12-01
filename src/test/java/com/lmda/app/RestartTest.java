package com.lmda.app;

import static com.lmda.app.support.TestPayloads.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.lmda.app.dto.CommentaryDetails.CommentaryItem;
import com.lmda.app.dto.ScoreData;
import com.lmda.app.model.ProviderMatchMapId;
import com.lmda.app.repository.ProviderMatchMapRepository;
import com.lmda.app.service.MatchService;
import com.lmda.app.service.ProviderDataIngestionService;
import com.lmda.app.support.TestPostgres;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

class RestartTest {

  private static ConfigurableApplicationContext startApp() {
    Map<String, Object> props = new HashMap<>(TestPostgres.datasourceProperties());
    props.put("server.port", "0");
    props.put("mock.generator.enabled", "false");
    props.put("poller.provider-b.enabled", "false");

    String[] args =
        props.entrySet().stream()
            .map(e -> "--" + e.getKey() + "=" + e.getValue())
            .toArray(String[]::new);
    return new SpringApplicationBuilder(LiveMatchDataAggregatorApplication.class).run(args);
  }

  @Test
  void stateSurvivesRestartAgainstSameDatabase() {
    Long matchId;
    try (ConfigurableApplicationContext first = startApp()) {
      first
          .getBean(JdbcTemplate.class)
          .execute(
              "TRUNCATE TABLE commentary, provider_snapshot, provider_match_map,"
                  + " webhook_deliveries, matches RESTART IDENTITY CASCADE");
      ProviderDataIngestionService ingestion = first.getBean(ProviderDataIngestionService.class);
      ingestion.ingestFromPushProvider(
          push("d1", snapshot(1, 1, 4, 0, "0.4"), ball("b1", 1, 1, "four")));
      ingestion.ingestFromPushProvider(
          push("d2", snapshot(2, 1, 4, 1, "0.5"), ball("b2", 2, 1, "out")));
      ingestion.ingestFromPushProvider(push("d3", null, ball("b2", 2, 2, "out, review stays out")));

      matchId =
          first
              .getBean(ProviderMatchMapRepository.class)
              .findById(new ProviderMatchMapId(PROVIDER_A, A_MATCH_ID))
              .orElseThrow()
              .getMatchId();
    }

    try (ConfigurableApplicationContext second = startApp()) {
      MatchService matchService = second.getBean(MatchService.class);

      ScoreData score = matchService.getScoreData(matchId, null);
      assertThat(score.status()).isEqualTo("LIVE");
      assertThat(score.runs()).isEqualTo(4);
      assertThat(score.wickets()).isEqualTo(1);
      assertThat(score.overs()).isEqualTo("0.5");

      List<CommentaryItem> items =
          matchService.getMatchCommentary(matchId, null, null, null).items();
      assertThat(items).extracting(CommentaryItem::ballId).containsExactly("b1", "b2");
      assertThat(items.get(1).text()).isEqualTo("out, review stays out");

      assertThat(
              second
                  .getBean(ProviderDataIngestionService.class)
                  .ingestFromPushProvider(
                      push("d2", snapshot(2, 1, 4, 1, "0.5"), ball("b2", 2, 1, "out"))))
          .isEqualTo(com.lmda.app.constants.ProviderRespStatus.DUPLICATE);
    }
  }
}
