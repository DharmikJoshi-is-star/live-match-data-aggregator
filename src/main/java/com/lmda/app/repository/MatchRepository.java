package com.lmda.app.repository;

import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import com.lmda.app.model.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
  List<Match> findAllByMatchStatus(MatchStatus status);
}
