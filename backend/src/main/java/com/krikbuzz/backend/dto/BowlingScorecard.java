package com.krikbuzz.backend.dto;

public record BowlingScorecard(

        String playerId,
        String playerName,
        String imageUrl,

        String overs,
        int balls,
        int maidens,
        int runs,
        int wickets,

        int dotBalls,
        int fours,
        int sixes,

        double economy,
        double bowlingAverage,
        double bowlingStrikeRate,

        boolean currentBowler,
        boolean captain

) {
}