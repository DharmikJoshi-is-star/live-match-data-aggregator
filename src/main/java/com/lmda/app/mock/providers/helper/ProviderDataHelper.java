package com.lmda.app.mock.providers.helper;

import com.lmda.app.mock.cricketmatch.CricketMatch;
import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ProviderDataHelper {
  private static final List<Integer> random_1outOf13PossibleChance =
      new ArrayList<>(List.of(0, 2, 4, 6, 8, 10, 3, 12, 14, 16, 18, 20, 22));

  private static final List<Integer> random_5outOf10PossibleChance =
      new ArrayList<>(List.of(1, 0, 1, 0, 1, 1, 0, 1, 0, 0));

  public static boolean getRandomFlag(Random random) {
    int val =
        random_1outOf13PossibleChance.get(random.nextInt(random_5outOf10PossibleChance.size()));
    return val % 2 != 0;
  }

  public static String generateBallId(Integer innings, Float overs) {
    return String.format("inn%s-%.1f", innings, overs);
  }

  public static String generateBallId(CricketMatch cricketMatch) {
    if (MatchStatus.LIVE.equals(cricketMatch.getStatus())) {
      return generateBallId(cricketMatch.getInnings(), cricketMatch.getCurrentOver());
    }
    return String.format(
        "inn%s-%s", cricketMatch.getInnings(), cricketMatch.getStatus().name().toLowerCase());
  }
}
