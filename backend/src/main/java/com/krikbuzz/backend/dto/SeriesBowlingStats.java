
package com.krikbuzz.backend.dto;

public record SeriesBowlingStats(

        int rank,

        String playerId,
        String playerName,
        String imageUrl,

        String teamId,
        String teamName,
        String teamShortName,
        String teamFlagCode,

        int matches,
        int innings,

        int totalBalls,
        String totalOvers,
        int maidens,

        int totalRuns,
        int totalWickets,

        int dotBalls,
        int foursConceded,
        int sixesConceded,

        int bestBowlingWickets,
        int bestBowlingRuns,
        String bestBowlingFigures,

        int fourWicketHauls,
        int fiveWicketHauls,

        Double bowlingAverage,
        double economy,
        Double bowlingStrikeRate,

        double dotBallPercentage

) {
}
