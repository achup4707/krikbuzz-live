package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.Innings;
import com.krikbuzz.backend.entity.Player;
import com.krikbuzz.backend.util.CricketRules;

import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class DeliveryOutcomeService {

    private static final int[] OUTCOMES = {
            0, 1, 2, 3, 4, 6, CricketRules.WICKET
    };

    public int generateOutcome(Innings innings) {

        Player batter = innings.getStriker();

        // Default delivery probabilities
        double[] weights = {
                30, 30, 12, 2, 15, 6, 5
        };

        // Adjust according to batter's role
        adjustForBatter(weights, batter);

        // Adjust according to match phase
        adjustForMatchPhase(weights, innings);

        // Adjust according to chasing pressure
        adjustForChase(weights, innings);

        return selectOutcome(weights);
    }

    private void adjustForBatter(
            double[] weights, Player batter) {

        if (batter == null) {
            return;
        }

        String role = batter.getRole();

        if (CricketRules.BOWLER.equals(role)) {

            // Tail-end batters
            weights[0] += 10;
            weights[1] -= 5;
            weights[4] -= 5;
            weights[5] -= 3;
            weights[6] += 8;

        } else if (CricketRules.ALL_ROUNDER.equals(role)) {

            // All-rounders
            weights[0] -= 2;
            weights[5] += 2;
            weights[6] += 1;
        }
    }

    private void adjustForMatchPhase(
            double[] weights, Innings innings) {

        int balls = innings.getBalls();

        if (balls < 36) {

            // Powerplay: first six overs
            weights[4] += 4;
            weights[0] -= 3;

        } else if (balls >= 90) {

            // Death overs: final five overs
            weights[4] += 4;
            weights[5] += 5;
            weights[6] += 3;
            weights[0] -= 5;
            weights[1] -= 3;

        } else {

            // Middle overs
            weights[1] += 5;
            weights[2] += 2;
            weights[5] -= 1;
        }
    }

    private void adjustForChase(
            double[] weights, Innings innings) {

        if (innings.getInningsNumber()
                != CricketRules.SECOND_INNINGS) {

            return;
        }

        int runsRequired =
                CricketRules.calculateRunsRequired(
                        innings.getTarget(),
                        innings.getRuns()
                );

        int ballsRemaining =
                CricketRules.calculateBallsRemaining(
                        innings.getTotalOvers(),
                        innings.getBalls()
                );

        double requiredRunRate =
                CricketRules.calculateRequiredRunRate(
                        runsRequired,
                        ballsRemaining
                );

        if (requiredRunRate >= 12.0) {

            // High-pressure chase
            weights[4] += 5;
            weights[5] += 6;
            weights[6] += 4;
            weights[0] -= 4;
            weights[1] -= 5;

        } else if (requiredRunRate <= 6.0) {

            // Comfortable chase
            weights[1] += 6;
            weights[2] += 3;
            weights[5] -= 2;
            weights[6] -= 1;
        }
    }

    private int selectOutcome(double[] weights) {

        double totalWeight = 0;

        // Prevent negative weights
        for (int i = 0; i < weights.length; i++) {

            weights[i] = Math.max(0, weights[i]);

            totalWeight += weights[i];
        }

        double randomValue =
                ThreadLocalRandom.current()
                        .nextDouble(totalWeight);

        double cumulativeWeight = 0;

        for (int i = 0; i < weights.length; i++) {

            cumulativeWeight += weights[i];

            if (randomValue < cumulativeWeight) {
                return OUTCOMES[i];
            }
        }

        return 0;
    }

    public String getOutcomeName(int outcome) {

        return switch (outcome) {

            case 0 -> "DOT";
            case 1 -> "ONE";
            case 2 -> "TWO";
            case 3 -> "THREE";
            case 4 -> "FOUR";
            case 6 -> "SIX";
            case CricketRules.WICKET -> "WICKET";

            default -> "OTHER";
        };
    }
}