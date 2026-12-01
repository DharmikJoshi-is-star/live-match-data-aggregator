package com.lmda.app.repository;

import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import com.lmda.app.model.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
  List<Match> findAllByStatus(MatchStatus status);

  List<Match> findAllByStatusIn(List<MatchStatus> statuses);

  Optional<Match> findByName(String name);

  @Modifying
  @Query(
      value =
          """
      INSERT INTO matches (name, status, primary_provider)
      VALUES (:name, :status, :primaryProvider)
      ON CONFLICT (name) DO NOTHING
      """,
      nativeQuery = true)
  int insertIfAbsent(
      @Param("name") String name,
      @Param("status") String status,
      @Param("primaryProvider") String primaryProvider);
}
