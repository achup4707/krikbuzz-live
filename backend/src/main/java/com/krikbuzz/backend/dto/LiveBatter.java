
package com.krikbuzz.backend.dto;

public record LiveBatter(

        String playerId,
        String playerName,
        String imageUrl,
        String teamId,
        int jerseyNumber,

        int runs,
        int balls,
        int fours,
        int sixes,
        double strikeRate,

        boolean striker,
        boolean captain,
        boolean wicketKeeper

) {
}
