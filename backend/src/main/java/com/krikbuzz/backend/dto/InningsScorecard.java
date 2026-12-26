package com.krikbuzz.backend.dto;

import java.util.List;

public record InningsScorecard(

        int inningsNumber,

        String battingTeamId,
        String battingTeamName,
        String battingTeamShortName,
        String battingTeamFlagCode,

        String bowlingTeamId,
        String bowlingTeamName,
        String bowlingTeamShortName,
        String bowlingTeamFlagCode,

        int runs,
        int wickets,
        int balls,
        String overs,
        int totalOvers,

        int extras,
        int target,

        double runRate,
        double requiredRunRate,

        int runsRequired,
        int ballsRemaining,

        String status,

        List<BattingScorecard> batting,
        List<BowlingScorecard> bowling

) {
}