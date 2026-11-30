package com.lmda.app.repository;

import com.lmda.app.model.Commentary;
import com.lmda.app.model.CommentaryId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentaryRepository extends JpaRepository<Commentary, CommentaryId> {
  List<Commentary> findAllById(CommentaryId id);

  List<Commentary> findAllById_MatchIdAndId_ProviderOrderBySequenceDesc(
      Long matchId, String provider);
}
