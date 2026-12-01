package com.lmda.app.repository;

import com.lmda.app.model.ProviderSnapshot;
import com.lmda.app.model.SnapshotId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProviderSnapshotRepository extends JpaRepository<ProviderSnapshot, SnapshotId> {

  @Modifying
  @Query(
      value =
          """
      INSERT INTO provider_snapshot
        (match_id, provider, sequence, revision, status, innings, runs, wickets, overs,
         provider_timestamp, received_at, source)
      VALUES (:#{#s.id.matchId}, :#{#s.id.provider}, :#{#s.sequence}, :#{#s.revision},
              :#{#s.status}, :#{#s.innings}, :#{#s.runs}, :#{#s.wickets}, :#{#s.overs},
              :#{#s.providerTimestamp}, :#{#s.receivedAt}, :#{#s.source})
      ON CONFLICT (match_id, provider) DO UPDATE SET
        sequence = EXCLUDED.sequence, revision = EXCLUDED.revision, status = EXCLUDED.status,
        innings = EXCLUDED.innings, runs = EXCLUDED.runs, wickets = EXCLUDED.wickets,
        overs = EXCLUDED.overs, provider_timestamp = EXCLUDED.provider_timestamp,
        received_at = EXCLUDED.received_at, source = EXCLUDED.source
      WHERE (EXCLUDED.sequence, EXCLUDED.revision)
          > (provider_snapshot.sequence, provider_snapshot.revision)
      """,
      nativeQuery = true)
  int updateIfNewValue(@Param("s") ProviderSnapshot s);
}
