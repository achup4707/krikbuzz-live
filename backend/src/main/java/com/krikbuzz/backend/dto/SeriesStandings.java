
package com.krikbuzz.backend.dto;

public record SeriesStandings(

        int rank,

        String teamId,
        String teamName,
        String teamShortName,
        String flagCode,

        int matchesPlayed,
        int matchesWon,
        int matchesLost,
        int matchesTied,
        int matchesRemaining,

        int points,
        double winPercentage,

        boolean seriesLeader,
        boolean seriesWinner

) {
}
