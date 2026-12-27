package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.entity.Prediction;
import com.krikbuzz.backend.entity.UserPredictionStats;

import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.PredictionRepository;
import com.krikbuzz.backend.repository.UserPredictionStatsRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class PredictionArchiveService {

    private final PredictionRepository predictionRepository;
    private final UserPredictionStatsRepository statsRepository;
    private final MatchRepository matchRepository;

    public PredictionArchiveService(
            PredictionRepository predictionRepository,
            UserPredictionStatsRepository statsRepository,
            MatchRepository matchRepository) {

        this.predictionRepository = predictionRepository;
        this.statsRepository = statsRepository;
        this.matchRepository = matchRepository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void archiveMatchPredictions(String matchId) {

        Match match = matchRepository.findByIdForUpdate(matchId)
                .orElseThrow();

        if (!"COMPLETED".equals(match.getStatus())) {
            throw new IllegalStateException(
                    "Cannot archive an unfinished match"
            );
        }

        List<Prediction> predictions = new ArrayList<>(
                predictionRepository.findByMatchId(matchId)
        );

        predictions.sort(
                Comparator.comparing(Prediction::getCreatedAt)
                        .thenComparing(Prediction::getId)
        );

        // Ensure older predictions are archived first

        for (Prediction prediction : predictions) {

            boolean olderPredictionExists =
                    predictionRepository
                            .findByUserIdOrderByCreatedAtDesc(
                                    prediction.getUserId()
                            )
                            .stream()
                            .anyMatch(other ->
                                    !matchId.equals(other.getMatchId())
                                            && Comparator
                                            .comparing(Prediction::getCreatedAt)
                                            .thenComparing(Prediction::getId)
                                            .compare(other, prediction) < 0
                            );

            if (olderPredictionExists) {
                throw new IllegalStateException(
                        "Older predictions must be archived first"
                );
            }
        }

        boolean completedSeries =
                match.getSeries() != null &&
                        "COMPLETED".equals(
                                match.getSeries().getStatus()
                        );

        for (Prediction prediction : predictions) {

            UserPredictionStats stats = statsRepository
                    .findByUserIdForUpdate(prediction.getUserId())
                    .orElseGet(() ->
                            new UserPredictionStats(
                                    prediction.getUserId()
                            )
                    );

            stats.setTotalPredictions(
                    stats.getTotalPredictions() + 1
            );

            boolean correct =
                    "CORRECT".equals(prediction.getStatus());

            boolean incorrect =
                    "INCORRECT".equals(prediction.getStatus());

            if (correct || incorrect) {

                stats.setResolvedPredictions(
                        stats.getResolvedPredictions() + 1
                );

                stats.setTotalPoints(
                        stats.getTotalPoints() +
                                prediction.getPoints()
                );

                if (completedSeries) {
                    stats.setCompletedSeriesParticipation(true);
                }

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
            }

            statsRepository.saveAndFlush(stats);
        }

        // Delete only after statistics have been preserved

        predictionRepository.deleteAll(predictions);
        predictionRepository.flush();
    }
}