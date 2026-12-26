package com.krikbuzz.backend.dto;

import java.time.Instant;

public record MatchUpdate(

        // Match identification
        String matchId,

        // Current match scoreboard
        String battingTeam,
        int runs,
        int wickets,
        int balls,
        int totalOvers,
        String status,

        // Latest delivery information
        int ballNumber,
        int ballRuns,
        boolean wicket,
        String commentary,
        Instant timestamp,

        // Team information
        String team1,
        String team2,

        // Current innings information
        int currentInnings,
        int totalDeliveries,
        int target,

        // Current match statistics
        String overs,
        double currentRunRate,
        double requiredRunRate,
        int runsRequired,
        int ballsRemaining,

        // Players for the upcoming delivery
        String strikerId,
        String strikerName,

        String nonStrikerId,
        String nonStrikerName,

        String currentBowlerId,
        String currentBowlerName,

        // Players involved in the latest delivery
        String batterId,
        String batterName,

        String bowlerId,
        String bowlerName,

        String dismissedPlayerId,
        String dismissedPlayerName,
        String dismissalType,

        // Latest delivery innings information
        int inningsNumber,
        int inningsBallNumber,
        String overNumber,
        String deliveryBattingTeam,
        int deliveryTotalRuns,
        int deliveryTotalWickets,

        // Delivery outcome
        String outcome,

        // Match result information
        String winner,
        String result,
        String winningMargin,

        // Major match events
        boolean inningsCompleted,
        boolean matchCompleted

) {
}