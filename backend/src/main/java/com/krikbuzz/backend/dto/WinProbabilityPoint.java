
package com.krikbuzz.backend.dto;

import java.time.Instant;

public record WinProbabilityPoint(

        int ballNumber,

        int inningsNumber,
        int inningsBallNumber,

        String overNumber,

        int runs,
        int wickets,

        String outcome,

        String batterName,
        String bowlerName,

        double team1WinProbability,
        double team2WinProbability,

        Instant timestamp

) {}
