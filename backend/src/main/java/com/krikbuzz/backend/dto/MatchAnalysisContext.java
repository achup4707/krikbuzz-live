
package com.krikbuzz.backend.dto;

public record MatchAnalysisContext(

        String matchId,
        String analysisType,
        String title,

        String team1,
        String team2,

        String matchStatus,
        String battingTeam,

        int inningsNumber,
        int ballNumber,

        int runs,
        int wickets,
        String overs,

        int target,
        int runsRequired,
        int ballsRemaining,

        double currentRunRate,
        double requiredRunRate,

        double team1WinProbability,
        double team2WinProbability,

        String featuredPlayerId,
        String featuredPlayerName,

        String battingPerformances,
        String bowlingPerformances,
        String recentDeliveries,

        String winner,
        String result,

        String scorecardSummary

) {
}
