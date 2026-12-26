package com.krikbuzz.backend.dto;

import java.util.List;

public record TeamSquad(

        String teamId,
        String teamName,
        String shortName,
        String country,
        String flagCode,

        String primaryColor,
        String secondaryColor,

        int totalPlayers,
        int playingXICount,
        int reserveCount,

        PlayerProfile captain,
        PlayerProfile wicketKeeper,

        List<PlayerProfile> playingXI,
        List<PlayerProfile> reserves

) {
}