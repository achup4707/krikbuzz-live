
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.Match;
import org.springframework.stereotype.Service;

@Service
public class WinProbabilityService {

    private static final double BENCHMARK_RUN_RATE = 8.5;
    private static final int MAX_WICKETS = 10;

    public record WinProbability(
            double team1WinProbability,
            double team2WinProbability
    ) {}

    public WinProbability calculate(Match match) {

        // Upcoming match
        if ("UPCOMING".equals(match.getStatus())) {
            return new WinProbability(50.0, 50.0);
        }

        // Completed match
        if ("COMPLETED".equals(match.getStatus())) {

            if (match.getTeam1().equals(match.getWinner())) {
                return new WinProbability(100.0, 0.0);
            }

            if (match.getTeam2().equals(match.getWinner())) {
                return new WinProbability(0.0, 100.0);
            }

            // Tied match
            return new WinProbability(50.0, 50.0);
        }

        int runs = match.getRuns();
        int wickets = match.getWickets();
        int balls = match.getBalls();

        int totalBalls = match.getTotalOvers() * 6;

        int ballsRemaining = Math.max(0, totalBalls - balls);

        int wicketsRemaining = Math.max(0, MAX_WICKETS - wickets);

        double battingProbability;

        if (match.getCurrentInnings() == 1) {

            battingProbability = calculateFirstInnings(
                    runs,
                    wicketsRemaining,
                    balls,
                    ballsRemaining,
                    totalBalls
            );

        } else {

            battingProbability = calculateSecondInnings(
                    runs,
                    wicketsRemaining,
                    balls,
                    ballsRemaining,
                    match.getTarget()
            );
        }

        // Prevent premature certainty during a live match
        battingProbability = Math.max(
                1.0,
                Math.min(99.0, battingProbability)
        );

        double team1Probability;

        if (match.getTeam1().equals(match.getBattingTeam())) {

            team1Probability = battingProbability;

        } else {

            team1Probability = 100.0 - battingProbability;
        }

        team1Probability = round(team1Probability);

        double team2Probability = round(
                100.0 - team1Probability
        );

        return new WinProbability(
                team1Probability,
                team2Probability
        );
    }

    private double calculateFirstInnings(
            int runs,
            int wicketsRemaining,
            int balls,
            int ballsRemaining,
            int totalBalls
    ) {

        // Blend observed scoring rate with a neutral benchmark
        double estimatedRunRate =
                (runs + BENCHMARK_RUN_RATE * 2.0)
                        / ((balls / 6.0) + 2.0);

        // Reduce projected scoring when wickets are lost
        double wicketFactor =
                0.45 + 0.55 * (wicketsRemaining / 10.0);

        double projectedScore = runs;

        if (wicketsRemaining > 0) {

            projectedScore += estimatedRunRate
                    * (ballsRemaining / 6.0)
                    * wicketFactor;
        }

        double benchmarkScore =
                BENCHMARK_RUN_RATE * totalBalls / 6.0;

        double scoreAdvantage =
                projectedScore - benchmarkScore;

        return sigmoid(scoreAdvantage / 35.0) * 100.0;
    }

    private double calculateSecondInnings(
            int runs,
            int wicketsRemaining,
            int balls,
            int ballsRemaining,
            int target
    ) {

        int runsRequired = Math.max(0, target - runs);

        if (runsRequired == 0) {
            return 100.0;
        }

        if (ballsRemaining == 0 || wicketsRemaining == 0) {

            return runs == target - 1 ? 50.0 : 0.0;
        }

        double requiredRunRate =
                runsRequired * 6.0 / ballsRemaining;

        double estimatedRunRate =
                (runs + BENCHMARK_RUN_RATE * 2.0)
                        / ((balls / 6.0) + 2.0);

        double wicketFactor =
                0.45 + 0.55 * (wicketsRemaining / 10.0);

        double achievableRunRate =
                estimatedRunRate * wicketFactor;

        double expectedRemainingRuns =
                achievableRunRate * ballsRemaining / 6.0;

        double runAdvantage =
                expectedRemainingRuns - runsRequired;

        double uncertainty = Math.max(
                3.0,
                3.0 * Math.sqrt(ballsRemaining)
        );

        double ratePressure =
                (achievableRunRate - requiredRunRate) * 0.08;

        double score =
                runAdvantage / uncertainty + ratePressure;

        return sigmoid(score) * 100.0;
    }

    private double sigmoid(double value) {

        return 1.0 / (1.0 + Math.exp(-value));
    }

    private double round(double value) {

        return Math.round(value * 100.0) / 100.0;
    }
}
