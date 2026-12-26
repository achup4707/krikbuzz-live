package com.krikbuzz.backend.dto;

public record PlayerProfile(

        String playerId,
        String playerName,
        String imageUrl,

        String teamId,
        String teamName,
        String teamShortName,
        String teamFlagCode,

        String role,
        String battingStyle,
        String bowlingStyle,

        int jerseyNumber,
        int battingOrder,

        boolean playingXI,
        boolean captain,
        boolean wicketKeeper

) {
}