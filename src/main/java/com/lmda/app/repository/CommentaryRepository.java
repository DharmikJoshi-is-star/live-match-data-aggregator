package com.lmda.app.repository;

import com.lmda.app.model.Commentary;
import com.lmda.app.model.CommentaryId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CommentaryRepository extends JpaRepository<Commentary, CommentaryId> {
  @Query(
      value =
          """
      SELECT * FROM (
          SELECT *
          FROM commentary
          WHERE match_id = :matchId
            AND provider = :provider
          ORDER BY sequence DESC
          LIMIT CAST(:limit AS INTEGER)
      ) t
      ORDER BY
          CASE WHEN :direction = 'DESC' THEN t.sequence END DESC,
          t.sequence ASC
      """,
      nativeQuery = true)
  List<Commentary> getCommentaries(
      @Param("matchId") Long matchId,
      @Param("provider") String provider,
      @Param("limit") Integer limit,
      @Param("direction") String direction);
}
