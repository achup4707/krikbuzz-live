
package com.krikbuzz.backend.dto;

import java.util.List;

public record WinProbabilityHistory(

        String matchId,

        String team1,
        String team2,

        String matchStatus,

        int totalDeliveries,
        int recordedDeliveries,

        double currentTeam1WinProbability,
        double currentTeam2WinProbability,

        String model,

        List<WinProbabilityPoint> history

) {}
