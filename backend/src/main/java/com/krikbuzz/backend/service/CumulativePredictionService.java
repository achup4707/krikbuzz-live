package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.entity.Prediction;
import com.krikbuzz.backend.entity.UserPredictionStats;

import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.PredictionRepository;
import com.krikbuzz.backend.repository.UserPredictionStatsRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class CumulativePredictionService {

    private final UserPredictionStatsRepository statsRepository;
    private final PredictionRepository predictionRepository;
    private final MatchRepository matchRepository;

    public CumulativePredictionService(
            UserPredictionStatsRepository statsRepository,
            PredictionRepository predictionRepository,
            MatchRepository matchRepository) {

        this.statsRepository = statsRepository;
        this.predictionRepository = predictionRepository;
        this.matchRepository = matchRepository;
    }

    // Combine archived statistics and retained predictions

    @Transactional(readOnly = true)
    public UserPredictionStats getUserStatistics(Long userId) {

        UserPredictionStats archived = statsRepository
                .findById(userId)
                .orElseGet(() -> new UserPredictionStats(userId));

        UserPredictionStats combined = copyStatistics(archived);

        List<Prediction> predictions = predictionRepository
                .findByUserIdOrderByCreatedAtDesc(userId);

        applyPredictions(combined, predictions);

        return combined;
    }

    // Copy statistics without modifying the database entity

    private UserPredictionStats copyStatistics(
            UserPredictionStats source) {

        UserPredictionStats copy =
                new UserPredictionStats(source.getUserId());

        copy.setTotalPredictions(source.getTotalPredictions());
        copy.setResolvedPredictions(source.getResolvedPredictions());
        copy.setCorrectPredictions(source.getCorrectPredictions());
        copy.setTotalPoints(source.getTotalPoints());
        copy.setCorrectSixes(source.getCorrectSixes());
        copy.setCorrectWickets(source.getCorrectWickets());
        copy.setCurrentStreak(source.getCurrentStreak());
        copy.setLongestStreak(source.getLongestStreak());

        copy.setCompletedSeriesParticipation(
                source.isCompletedSeriesParticipation()
        );

        return copy;
    }

    // Calculate statistics in chronological order

    private void applyPredictions(
            UserPredictionStats stats,
            List<Prediction> predictions) {

        List<Prediction> chronological =
                new ArrayList<>(predictions);

        chronological.sort(
                Comparator.comparing(Prediction::getCreatedAt)
                        .thenComparing(Prediction::getId)
        );

        for (Prediction prediction : chronological) {

            stats.setTotalPredictions(
                    stats.getTotalPredictions() + 1
            );

            boolean correct =
                    "CORRECT".equals(prediction.getStatus());

            boolean incorrect =
                    "INCORRECT".equals(prediction.getStatus());

            if (!correct && !incorrect) {
                continue;
            }

            stats.setResolvedPredictions(
                    stats.getResolvedPredictions() + 1
            );

            stats.setTotalPoints(
                    stats.getTotalPoints() +
                            prediction.getPoints()
            );

            if (correct) {

                stats.setCorrectPredictions(
                        stats.getCorrectPredictions() + 1
                );

                stats.setCurrentStreak(
                        stats.getCurrentStreak() + 1
                );

                stats.setLongestStreak(
                        Math.max(
                                stats.getLongestStreak(),
                                stats.getCurrentStreak()
                        )
                );

                if ("SIX".equals(
                        prediction.getPredictedOutcome())) {

                    stats.setCorrectSixes(
                            stats.getCorrectSixes() + 1
                    );
                }

                if ("WICKET".equals(
                        prediction.getPredictedOutcome())) {

                    stats.setCorrectWickets(
                            stats.getCorrectWickets() + 1
                    );
                }

            } else {

                stats.setCurrentStreak(0);
            }

            if (!stats.isCompletedSeriesParticipation()) {

                Match match = matchRepository
                        .findById(prediction.getMatchId())
                        .orElse(null);

                if (match != null &&
                        match.getSeries() != null &&
                        "COMPLETED".equals(
                                match.getSeries().getStatus())) {

                    stats.setCompletedSeriesParticipation(true);
                }
            }
        }
    }

    // Calculate lifetime prediction accuracy

    public double calculateAccuracy(
            UserPredictionStats stats) {

        if (stats.getResolvedPredictions() == 0) {
            return 0.0;
        }

        return stats.getCorrectPredictions() * 100.0
                / stats.getResolvedPredictions();
    }
}