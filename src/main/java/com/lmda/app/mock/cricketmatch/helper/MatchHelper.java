package com.lmda.app.mock.cricketmatch.helper;

import com.lmda.app.mock.cricketmatch.constant.Commentary;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MatchHelper {
  private static Random randomRunDecider = new Random();
  private static List<Integer> runDecider =
      new ArrayList<>(List.of(0, 1, 2, 3, 4, 6, 0, 1, 2, 1, 1, 1, 2, 4));

  private static Random randomWicketDecider = new Random();
  private static List<Integer> wicketDecider =
      new ArrayList<>(List.of(0, 2, 4, 6, 8, 10, 3, 12, 14, 16));

  private static Random randomAbandonDecider = new Random();

  // roughly 1 match in 3 gets abandoned (5 over match = ~60 balls)
  public static boolean isMatchAbandoned() {
    return randomAbandonDecider.nextInt(180) == 0;
  }

  public static Integer generateRuns() {
    return runDecider.get(randomRunDecider.nextInt(runDecider.size()));
  }

  public static boolean isWicket(Integer run) {
    if (run > 0) {
      return false;
    }
    Integer randomValue = wicketDecider.get(randomWicketDecider.nextInt(wicketDecider.size()));
    return randomValue % 2 != 0;
  }

  public static String commentaryText(Integer run, boolean isWicket) {
    return switch (run) {
      case 0 -> isWicket ? Commentary.WICKET : Commentary.DOT_BALL;
      case 1, 2, 3 -> String.format(Commentary.QUICK_RUNS, run);
      case 4 -> Commentary.FOUR;
      case 6 -> Commentary.SIX;
      default -> Commentary.DEFAULT;
    };
  }
}
