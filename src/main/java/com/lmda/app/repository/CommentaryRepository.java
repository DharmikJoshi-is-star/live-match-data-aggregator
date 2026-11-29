package com.lmda.app.repository;

import com.lmda.app.model.Commentary;
import com.lmda.app.model.CommentaryId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentaryRepository extends JpaRepository<Commentary, CommentaryId> {}
