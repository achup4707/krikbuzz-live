
package com.krikbuzz.backend.dto;

public record PlayerOfMatchResponse(

        String matchId,

        String playerId,

        String playerName,

        String imageUrl,

        String teamId,

        String teamName,

        String teamFlagCode,

        String role,

        int battingRuns,

        int battingBalls,

        int fours,

        int sixes,

        double battingStrikeRate,

        boolean dismissed,

        int bowlingBalls,

        String bowlingOvers,

        int bowlingRuns,

        int bowlingWickets,

        int bowlingMaidens,

        double bowlingEconomy,

        double battingImpact,

        double bowlingImpact,

        double totalImpact,

        boolean winningTeam,

        String reason

) {
}
