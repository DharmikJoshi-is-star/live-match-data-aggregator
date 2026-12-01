package com.lmda.app.support;

import com.lmda.app.constants.Provider;
import com.lmda.app.dto.CommentaryDetails;
import com.lmda.app.dto.ScoreData;
import com.lmda.app.model.ProviderMatchMapId;
import com.lmda.app.repository.ProviderMatchMapRepository;
import com.lmda.app.service.MatchService;
import com.lmda.app.service.ProviderDataIngestionService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(properties = {"mock.generator.enabled=false", "poller.provider-b.enabled=false"})
public abstract class IntegrationTest {

  @Autowired protected ProviderDataIngestionService ingestion;
  @Autowired protected MatchService matchService;
  @Autowired protected ProviderMatchMapRepository providerMatchMapRepository;
  @Autowired protected JdbcTemplate jdbc;

  @DynamicPropertySource
  static void database(DynamicPropertyRegistry registry) {
    TestPostgres.datasourceProperties().forEach((key, value) -> registry.add(key, () -> value));
  }

  @BeforeEach
  void cleanDatabase() {
    jdbc.execute(
        "TRUNCATE TABLE commentary, provider_snapshot, provider_match_map, webhook_deliveries,"
            + " matches RESTART IDENTITY CASCADE");
  }

  /** Our client match id for a provider's match id. */
  protected Long matchIdFor(String provider, String providerMatchId) {
    return providerMatchMapRepository
        .findById(new ProviderMatchMapId(provider, providerMatchId))
        .orElseThrow(() -> new AssertionError("no mapping for " + providerMatchId))
        .getMatchId();
  }

  protected ScoreData score(Long matchId, Provider provider) {
    return matchService.getScoreData(matchId, provider);
  }

  protected List<CommentaryDetails.CommentaryItem> commentary(Long matchId, Provider provider) {
    List<CommentaryDetails.CommentaryItem> items =
        matchService.getMatchCommentary(matchId, null, null, provider).items();
    return items == null ? List.of() : items;
  }

  protected static List<String> ballIds(List<CommentaryDetails.CommentaryItem> items) {
    return items.stream().map(CommentaryDetails.CommentaryItem::ballId).toList();
  }

  protected int countRows(String table) {
    return jdbc.queryForObject("SELECT count(*) FROM " + table, Integer.class);
  }
}
