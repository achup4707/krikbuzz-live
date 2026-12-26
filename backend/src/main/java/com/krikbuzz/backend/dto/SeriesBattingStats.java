
package com.krikbuzz.backend.dto;

public record SeriesBattingStats(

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
        int notOuts,

        int totalRuns,
        int totalBalls,
        int highestScore,

        boolean highestScoreNotOut,

        int fours,
        int sixes,

        int fifties,
        int hundreds,
        int ducks,

        Double battingAverage,
        double strikeRate

) {
}
