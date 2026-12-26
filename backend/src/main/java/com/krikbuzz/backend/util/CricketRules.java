package com.krikbuzz.backend.util;

public final class CricketRules {

    private CricketRules() {
    }

    // Match configuration
    public static final int TOTAL_OVERS = 20;
    public static final int BALLS_PER_OVER = 6;
    public static final int MAX_BALLS = 120;
    public static final int MAX_WICKETS = 10;
    public static final int PLAYING_XI = 11;
    public static final int MAX_BOWLER_OVERS = 4;
    public static final int MAX_BOWLER_BALLS = 24;

    // Simulation configuration
    public static final long DELIVERY_INTERVAL_MS = 3000L;

    // Innings numbers
    public static final int FIRST_INNINGS = 1;
    public static final int SECOND_INNINGS = 2;

    // Match and innings statuses
    public static final String UPCOMING = "UPCOMING";
    public static final String LIVE = "LIVE";
    public static final String COMPLETED = "COMPLETED";

    // Delivery outcomes
    public static final int WICKET = -1;

    // Player roles
    public static final String BATTER = "BATTER";
    public static final String BOWLER = "BOWLER";
    public static final String ALL_ROUNDER = "ALL_ROUNDER";
    public static final String WICKET_KEEPER = "WICKET_KEEPER";

    // Convert balls into cricket overs
    public static String formatOvers(int balls) {

        return (balls / BALLS_PER_OVER)
                + "."
                + (balls % BALLS_PER_OVER);
    }

    // Check whether an over has finished
    public static boolean isOverComplete(int balls) {

        return balls > 0 && balls % BALLS_PER_OVER == 0;
    }

    // Calculate current run rate
    public static double calculateRunRate(int runs, int balls) {

        if (balls <= 0) {
            return 0.0;
        }

        return roundTwoDecimals(
                (runs * 6.0) / balls
        );
    }

    // Calculate required run rate
    public static double calculateRequiredRunRate(
            int runsRequired,
            int ballsRemaining) {

        if (ballsRemaining <= 0 || runsRequired <= 0) {
            return 0.0;
        }

        return roundTwoDecimals(
                (runsRequired * 6.0) / ballsRemaining
        );
    }

    // Calculate remaining deliveries
    public static int calculateBallsRemaining(
            int totalOvers, int ballsBowled) {

        return Math.max(
                0,
                totalOvers * BALLS_PER_OVER - ballsBowled
        );
    }

    // Calculate remaining runs to win
    public static int calculateRunsRequired(
            int target, int currentRuns) {

        return Math.max(0, target - currentRuns);
    }

    // Calculate batting strike rate
    public static double calculateStrikeRate(
            int runs, int balls) {

        if (balls <= 0) {
            return 0.0;
        }

        return roundTwoDecimals(
                (runs * 100.0) / balls
        );
    }

    // Calculate bowling economy
    public static double calculateEconomy(
            int runsConceded, int ballsBowled) {

        return calculateRunRate(
                runsConceded, ballsBowled
        );
    }

    // Check whether an innings is finished
    public static boolean isInningsComplete(
            int balls,
            int wickets,
            int totalOvers) {

        return balls >= totalOvers * BALLS_PER_OVER
                || wickets >= MAX_WICKETS;
    }

    // Check whether the chasing team has won
    public static boolean isTargetAchieved(
            int runs, int target) {

        return target > 0 && runs >= target;
    }

    // Round decimal values
    public static double roundTwoDecimals(double value) {

        return Math.round(value * 100.0) / 100.0;
    }
}