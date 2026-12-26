
package com.krikbuzz.backend.dto;

public record LiveBowler(

        String playerId,
        String playerName,
        String imageUrl,
        String teamId,
        int jerseyNumber,

        String overs,
        int balls,
        int maidens,
        int runs,
        int wickets,
        int dotBalls,
        int fours,
        int sixes,
        double economy,

        boolean currentBowler,
        boolean captain

) {
}
