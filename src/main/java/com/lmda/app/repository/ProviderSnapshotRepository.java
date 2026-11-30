package com.lmda.app.repository;

import com.lmda.app.model.ProviderSnapshot;
import com.lmda.app.model.SnapshotId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProviderSnapshotRepository extends JpaRepository<ProviderSnapshot, SnapshotId> {}
