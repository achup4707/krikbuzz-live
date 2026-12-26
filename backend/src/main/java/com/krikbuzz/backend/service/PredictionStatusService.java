
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.PredictionStatus;
import com.krikbuzz.backend.entity.Innings;
import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.entity.Prediction;
import com.krikbuzz.backend.repository.InningsRepository;
import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.PredictionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PredictionStatusService {

    private final MatchRepository matchRepository;
    private final InningsRepository inningsRepository;
    private final PredictionRepository predictionRepository;

    private static final List<String> OUTCOMES = List.of(
            "DOT",
            "ONE",
            "TWO",
            "THREE",
            "FOUR",
            "SIX",
            "WICKET"
    );

    private static final int CORRECT_POINTS = 10;

    public PredictionStatusService(
            MatchRepository matchRepository,
            InningsRepository inningsRepository,
            PredictionRepository predictionRepository) {

        this.matchRepository = matchRepository;
        this.inningsRepository = inningsRepository;
        this.predictionRepository = predictionRepository;
    }

    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public PredictionStatus getPredictionStatus(
            String matchId,
            Long userId) {

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Match not found: " + matchId
                        )
                );

        Innings innings = inningsRepository
                .findByMatch_IdAndInningsNumber(
                        matchId,
                        match.getCurrentInnings()
                )
                .orElse(null);

        boolean live = "LIVE".equals(match.getStatus())
                && innings != null
                && "LIVE".equals(innings.getStatus());

        int nextBallNumber = live
                ? match.getTotalDeliveries() + 1
                : 0;

        int nextInningsBallNumber = live
                ? innings.getBalls() + 1
                : 0;

        String nextOverNumber = live
                ? formatDelivery(nextInningsBallNumber)
                : null;

        String strikerName = null;
        String bowlerName = null;

        if (live) {

            if (innings.getStriker() != null) {

                strikerName =
                        innings.getStriker().getName();
            }

            if (innings.getCurrentBowler() != null) {

                bowlerName =
                        innings.getCurrentBowler().getName();
            }
        }

        Prediction existingPrediction = null;

        // Check whether the user has already predicted
        // the next delivery of this particular match
        if (live && userId != null) {

            existingPrediction = predictionRepository
                    .findByUserIdOrderByCreatedAtDesc(userId)
                    .stream()
                    .filter(p -> matchId.equals(p.getMatchId()))
                    .filter(p -> p.getBallNumber()
                            == nextBallNumber)
                    .findFirst()
                    .orElse(null);
        }

        boolean alreadyPredicted =
                existingPrediction != null;

        boolean predictionsOpen =
                live && userId != null && !alreadyPredicted;

        String message;

        if ("COMPLETED".equals(match.getStatus())) {

            message = "Match has completed. Predictions are closed.";

        } else if (!live) {

            message = "Predictions will open when the match starts.";

        } else if (userId == null) {

            message = "Please log in to submit a prediction.";

        } else if (alreadyPredicted) {

            message = "You have already predicted this delivery.";

        } else {

            message = "Predict the outcome of the next delivery.";
        }

        return new PredictionStatus(

                match.getId(),
                match.getStatus(),
                match.getBattingTeam(),

                match.getCurrentInnings(),
                nextBallNumber,
                nextInningsBallNumber,
                nextOverNumber,

                strikerName,
                bowlerName,

                predictionsOpen,
                alreadyPredicted,

                existingPrediction == null
                        ? null
                        : existingPrediction.getPredictedOutcome(),

                existingPrediction == null
                        ? null
                        : existingPrediction.getStatus(),

                live ? OUTCOMES : List.of(),

                CORRECT_POINTS,
                message
        );
    }

    private String formatDelivery(int ballNumber) {

        if (ballNumber <= 0) {
            return "0.0";
        }

        int over = (ballNumber - 1) / 6;

        int ball = ((ballNumber - 1) % 6) + 1;

        return over + "." + ball;
    }
}
