package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.PredictionRequest;
import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.entity.Prediction;
import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.PredictionRepository;
import com.krikbuzz.backend.util.CricketRules;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final MatchRepository matchRepository;

    private static final int CORRECT_PREDICTION_POINTS = 10;

    private static final Set<String> VALID_OUTCOMES = Set.of(
            "DOT",
            "ONE",
            "TWO",
            "THREE",
            "FOUR",
            "SIX",
            "WICKET"
    );

    public PredictionService(
            PredictionRepository predictionRepository,
            MatchRepository matchRepository) {

        this.predictionRepository = predictionRepository;
        this.matchRepository = matchRepository;
    }

    // Submit a prediction for the next delivery
    @Transactional
    public Prediction submitPrediction(
            Long userId,
            PredictionRequest request) {

        Match match = matchRepository
                .findByIdForUpdate(request.getMatchId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Match not found"
                        ));

        // Predictions are allowed only for live matches
        if (!CricketRules.LIVE.equals(
                match.getStatus())) {

            throw new IllegalArgumentException(
                    "Predictions are allowed only for live matches"
            );
        }

        // Use the global delivery number
        int nextBallNumber =
                match.getTotalDeliveries() + 1;

        // Prevent predictions for past or future deliveries
        if (request.getBallNumber() != nextBallNumber) {

            throw new IllegalArgumentException(
                    "You can only predict the next delivery: "
                            + nextBallNumber
            );
        }

        String predictedOutcome =
                request.getPredictedOutcome();

        if (predictedOutcome == null) {

            throw new IllegalArgumentException(
                    "Prediction outcome is required"
            );
        }

        predictedOutcome = predictedOutcome
                .trim()
                .toUpperCase(Locale.ROOT);

        // Validate prediction outcome
        if (!VALID_OUTCOMES.contains(predictedOutcome)) {

            throw new IllegalArgumentException(
                    "Invalid prediction outcome"
            );
        }

        // Prevent duplicate predictions
        boolean alreadyPredicted =
                predictionRepository
                        .existsByUserIdAndMatchIdAndBallNumber(
                                userId,
                                match.getId(),
                                nextBallNumber
                        );

        if (alreadyPredicted) {

            throw new IllegalArgumentException(
                    "You have already predicted this delivery"
            );
        }

        // Create prediction
        Prediction prediction = new Prediction();

        prediction.setUserId(userId);
        prediction.setMatchId(match.getId());
        prediction.setBallNumber(nextBallNumber);

        prediction.setPredictedOutcome(
                predictedOutcome
        );

        prediction.setActualOutcome(null);
        prediction.setPoints(0);
        prediction.setStatus("PENDING");
        prediction.setCreatedAt(Instant.now());

        return predictionRepository.save(prediction);
    }

    // Evaluate predictions after a delivery
    @Transactional
    public void evaluatePredictions(
            String matchId,
            int ballNumber,
            int runs,
            boolean wicket) {

        String actualOutcome =
                getActualOutcome(runs, wicket);

        List<Prediction> predictions =
                predictionRepository
                        .findByMatchIdAndBallNumberAndStatus(
                                matchId,
                                ballNumber,
                                "PENDING"
                        );

        for (Prediction prediction : predictions) {

            prediction.setActualOutcome(actualOutcome);

            boolean correct =
                    actualOutcome.equals(
                            prediction.getPredictedOutcome()
                    );

            if (correct) {

                prediction.setStatus("CORRECT");

                prediction.setPoints(
                        CORRECT_PREDICTION_POINTS
                );

            } else {

                prediction.setStatus("INCORRECT");
                prediction.setPoints(0);
            }
        }

        predictionRepository.saveAll(predictions);
    }

    // Retrieve prediction history for a user
    @Transactional(readOnly = true)
    public List<Prediction> getUserPredictions(
            Long userId) {

        return predictionRepository
                .findByUserIdOrderByCreatedAtDesc(
                        userId
                );
    }

    // Convert delivery result into prediction outcome
    private String getActualOutcome(
            int runs, boolean wicket) {

        if (wicket) {
            return "WICKET";
        }

        return switch (runs) {

            case 0 -> "DOT";
            case 1 -> "ONE";
            case 2 -> "TWO";
            case 3 -> "THREE";
            case 4 -> "FOUR";
            case 6 -> "SIX";

            default -> "OTHER";
        };
    }
}