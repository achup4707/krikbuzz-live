package com.krikbuzz.backend.dto;

public record BattingScorecard(

        String playerId,
        String playerName,
        String imageUrl,

        int battingPosition,

        int runs,
        int balls,
        int fours,
        int sixes,

        double strikeRate,

        boolean hasBatted,
        boolean dismissed,

        String dismissalType,
        String dismissedBy,

        boolean striker,
        boolean nonStriker,

        boolean captain,
        boolean wicketKeeper

) {
}