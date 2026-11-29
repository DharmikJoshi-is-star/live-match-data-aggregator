package com.lmda.app.service;

import com.lmda.app.common.dto.PollDataDto;
import com.lmda.app.common.dto.PushDataDto;
import com.lmda.app.constants.Provider;
import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import com.lmda.app.model.Match;
import com.lmda.app.model.ProviderMatchMap;
import com.lmda.app.model.ProviderMatchMapId;
import com.lmda.app.repository.MatchRepository;
import com.lmda.app.repository.ProviderMatchMapRepository;

import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class MatchService {
  private MatchRepository matchRepository;
  private ProviderMatchMapRepository providerMatchMapRepository;

  public List<Match> getMatchByStatus(MatchStatus status) {
    return matchRepository.findAllByMatchStatus(status);
  }

  public List<ProviderMatchMap> findAllByMatchId(List<Long> matchIds) {
    return providerMatchMapRepository.findAllByMatchIds(matchIds);
  }

  public Optional<ProviderMatchMap> isProviderMatchIdExists(
      String provider, String providerMatchId) {
    return providerMatchMapRepository.findById(
        ProviderMatchMapId.builder().provider(provider).providerMatchId(providerMatchId).build());
  }

  public Long getOrCreateMatch(PollDataDto pollDataDto) {
    Optional<ProviderMatchMap> providerMatchMapOpt =
        isProviderMatchIdExists(pollDataDto.getProvider(), pollDataDto.getProviderMatchId());
    if (providerMatchMapOpt.isPresent()) {
      return providerMatchMapOpt.get().getMatchId();
    }
    return createMatch(
        pollDataDto.getTeam1(),
        pollDataDto.getTeam2(),
        pollDataDto.getProvider(),
        pollDataDto.getProviderMatchId());
  }

  public Long getOrCreateMatch(PushDataDto pushDataDto) {
    Optional<ProviderMatchMap> providerMatchMapOpt =
        isProviderMatchIdExists(pushDataDto.getProvider(), pushDataDto.getProviderMatchId());
    if (providerMatchMapOpt.isPresent()) {
      return providerMatchMapOpt.get().getMatchId();
    }
    return createMatch(
        pushDataDto.getTeam1(),
        pushDataDto.getTeam2(),
        pushDataDto.getProvider(),
        pushDataDto.getProviderMatchId());
  }

  public Long createMatch(String team1, String team2, String provider, String providerMatchId) {
    Match match =
        new Match(
            null,
            team1 + "Vs" + team2,
            MatchStatus.LIVE,
            Provider.getPrimaryProvider().orElse(null).getName());
    match = matchRepository.save(match);
    ProviderMatchMap providerMatchMap =
        new ProviderMatchMap(
            ProviderMatchMapId.builder()
                .provider(provider)
                .providerMatchId(providerMatchId)
                .build(),
            match.getId());
    providerMatchMapRepository.save(providerMatchMap);
    return match.getId();
  }

  public Match getMatchById(Long matchId) {
    return matchRepository.findById(matchId).orElse(null);
  }

  public void save(Match match) {
    matchRepository.save(match);
  }
}
