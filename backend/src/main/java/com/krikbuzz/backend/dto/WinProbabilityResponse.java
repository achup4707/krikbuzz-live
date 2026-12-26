
package com.krikbuzz.backend.dto;

import java.time.Instant;

public record WinProbabilityResponse(

        String matchId,
        String matchStatus,

        String team1,
        String team2,

        double team1WinProbability,
        double team2WinProbability,

        String battingTeam,

        int inningsNumber,
        int totalDeliveries,

        int runs,
        int wickets,

        String overs,

        int target,
        int runsRequired,
        int ballsRemaining,

        double currentRunRate,
        double requiredRunRate,

        String favoredTeam,
        String model,

        Instant timestamp

) {}
