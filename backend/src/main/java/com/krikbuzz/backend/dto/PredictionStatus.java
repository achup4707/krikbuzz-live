
package com.krikbuzz.backend.dto;

import java.util.List;

public record PredictionStatus(

        String matchId,
        String matchStatus,
        String battingTeam,

        int inningsNumber,
        int nextBallNumber,
        int nextInningsBallNumber,
        String nextOverNumber,

        String strikerName,
        String bowlerName,

        boolean predictionsOpen,
        boolean alreadyPredicted,

        String predictedOutcome,
        String predictionStatus,

        List<String> availableOutcomes,

        int pointsForCorrectPrediction,
        String message

) {
}
