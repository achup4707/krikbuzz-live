
package com.krikbuzz.backend.dto;

import java.time.Instant;

public record MatchFixture(

        String matchId,
        String seriesId,
        String seriesName,

        int matchNumber,
        String format,

        String team1Id,
        String team1Name,
        String team1ShortName,
        String team1FlagCode,

        String team2Id,
        String team2Name,
        String team2ShortName,
        String team2FlagCode,

        String venue,

        Instant scheduledAt,
        Instant startedAt,
        Instant completedAt,

        String status,

        Integer team1Runs,
        Integer team1Wickets,
        String team1Overs,

        Integer team2Runs,
        Integer team2Wickets,
        String team2Overs,

        int currentInnings,
        int totalOvers,
        int totalDeliveries,
        int target,

        String winner,
        String winningMargin,
        String result,

        String playerOfMatchId,
        String playerOfMatchName,
        String playerOfMatchImageUrl

) {
}
