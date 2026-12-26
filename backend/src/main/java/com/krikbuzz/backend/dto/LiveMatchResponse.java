
package com.krikbuzz.backend.dto;

import java.time.Instant;
import java.util.List;

public record LiveMatchResponse(

        String matchId,
        String seriesId,
        String seriesName,
        int matchNumber,
        String format,
        String venue,

        String status,
        Instant scheduledAt,
        Instant startedAt,
        Instant completedAt,

        LiveTeamScore team1,
        LiveTeamScore team2,

        String battingTeam,
        int currentInnings,
        int totalOvers,
        int totalDeliveries,

        int runs,
        int wickets,
        int balls,
        String overs,

        int target,
        int runsRequired,
        int ballsRemaining,
        double currentRunRate,
        double requiredRunRate,

        LiveBatter striker,
        LiveBatter nonStriker,
        LiveBowler currentBowler,

        List<RecentDelivery> recentDeliveries,

        String winner,
        String result,
        String winningMargin,

        String playerOfMatchId,
        String playerOfMatchName,
        String playerOfMatchImageUrl

) {
}
