package com.krikbuzz.backend.dto;

import java.time.Instant;
import java.util.List;

public record MatchScorecard(

        String matchId,

        String seriesId,
        String seriesName,
        int matchNumber,

        String team1Id,
        String team1Name,
        String team1ShortName,
        String team1FlagCode,

        String team2Id,
        String team2Name,
        String team2ShortName,
        String team2FlagCode,

        String venue,
        String status,

        Instant scheduledAt,
        Instant startedAt,
        Instant completedAt,

        int totalOvers,
        int currentInnings,
        int totalDeliveries,
        int target,

        String winner,
        String winningMargin,
        String result,

        String playerOfMatchId,
        String playerOfMatchName,
        String playerOfMatchImageUrl,

        List<InningsScorecard> innings

) {
}