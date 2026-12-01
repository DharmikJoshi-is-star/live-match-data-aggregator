package com.lmda.app.repository;

import com.lmda.app.model.Commentary;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

@Repository
@AllArgsConstructor
public class CommentaryDAO {

  private final NamedParameterJdbcTemplate jdbc;

  public int updateBulkOrInsertIfNewValue(List<Commentary> items) {
    String QUERY =
        """
       INSERT INTO commentary
               (match_id, provider, ball_id, sequence, revision, innings, over_no, ball_no, text,
                occurred_at, provider_timestamp)
             VALUES (:matchId, :provider, :ballId, :sequence, :revision, :innings, :overNo, :ballNo, :text,
                     :occurredAt, :providerTimestamp)
             ON CONFLICT (match_id, provider, ball_id) DO UPDATE SET
               sequence = EXCLUDED.sequence, revision = EXCLUDED.revision, innings = EXCLUDED.innings,
               over_no = EXCLUDED.over_no, ball_no = EXCLUDED.ball_no, text = EXCLUDED.text,
               provider_timestamp = EXCLUDED.provider_timestamp, occurred_at = EXCLUDED.occurred_at
             WHERE EXCLUDED.revision > commentary.revision
       """;

    if (items.isEmpty()) return 0;

    SqlParameterSource[] params =
        items.stream()
            .map(
                commentary ->
                    new MapSqlParameterSource()
                        .addValue("matchId", commentary.getId().getMatchId())
                        .addValue("provider", commentary.getId().getProvider())
                        .addValue("ballId", commentary.getId().getBallId())
                        .addValue("sequence", commentary.getSequence())
                        .addValue("revision", commentary.getRevision())
                        .addValue("innings", commentary.getInnings())
                        .addValue("overNo", commentary.getOverNo())
                        .addValue("ballNo", commentary.getBallNo())
                        .addValue("text", commentary.getText())
                        .addValue(
                            "providerTimestamp",
                            commentary.getProviderTimestamp() == null
                                ? null
                                : Timestamp.from(commentary.getProviderTimestamp()))
                        .addValue("occurredAt", Timestamp.from(commentary.getOccurredAt())))
            .toArray(SqlParameterSource[]::new);

    int[] rows = jdbc.batchUpdate(QUERY, params);
    return Arrays.stream(rows).map(r -> r > 0 ? 1 : 0).sum();
  }
}
