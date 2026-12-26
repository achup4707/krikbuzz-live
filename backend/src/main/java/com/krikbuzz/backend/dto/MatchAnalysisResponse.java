
package com.krikbuzz.backend.dto;

import java.time.Instant;

public record MatchAnalysisResponse(

        Long id,

        String matchId,

        String analysisType,

        String title,

        String analysis,

        String source,

        int inningsNumber,

        int ballNumber,

        String battingTeam,

        int runs,

        int wickets,

        String overs,

        int target,

        double currentRunRate,

        double requiredRunRate,

        double team1WinProbability,

        double team2WinProbability,

        String featuredPlayerId,

        String featuredPlayerName,

        Instant createdAt

) {
}
