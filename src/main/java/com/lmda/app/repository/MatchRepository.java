package com.lmda.app.repository;

import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import com.lmda.app.model.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
  List<Match> findAllByStatus(MatchStatus status);
  Optional<Match> findByNameAndStatus(String name, MatchStatus status);
}
