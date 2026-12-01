package com.lmda.app.repository;

import com.lmda.app.constants.Provider;
import com.lmda.app.model.ProviderMatchMap;
import com.lmda.app.model.ProviderMatchMapId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProviderMatchMapRepository
    extends JpaRepository<ProviderMatchMap, ProviderMatchMapId> {

  Optional<ProviderMatchMap> findById(ProviderMatchMapId id);

  List<ProviderMatchMap> findByMatchIdIn(List<Long> matchIds);

  List<ProviderMatchMap> findByMatchId(Long matchId);

  Optional<ProviderMatchMap> findAllByMatchIdAndId_Provider(Long matchId, Provider provider);
}
