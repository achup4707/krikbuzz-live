
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.Badge;
import com.krikbuzz.backend.entity.UserBadge;
import com.krikbuzz.backend.entity.User;
import com.krikbuzz.backend.entity.Prediction;
import com.krikbuzz.backend.entity.Match;

import com.krikbuzz.backend.repository.BadgeRepository;
import com.krikbuzz.backend.repository.UserBadgeRepository;
import com.krikbuzz.backend.repository.UserRepository;
import com.krikbuzz.backend.repository.PredictionRepository;
import com.krikbuzz.backend.repository.MatchRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class BadgeEvaluationService {

    private static final Logger log =
            LoggerFactory.getLogger(
                    BadgeEvaluationService.class
            );

    private final BadgeRepository badgeRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final UserRepository userRepository;
    private final PredictionRepository predictionRepository;
    private final MatchRepository matchRepository;

    public BadgeEvaluationService(
            BadgeRepository badgeRepository,
            UserBadgeRepository userBadgeRepository,
            UserRepository userRepository,
            PredictionRepository predictionRepository,
            MatchRepository matchRepository
    ) {

        this.badgeRepository = badgeRepository;
        this.userBadgeRepository = userBadgeRepository;
        this.userRepository = userRepository;
        this.predictionRepository = predictionRepository;
        this.matchRepository = matchRepository;
    }

    // ==========================================
    // EVALUATE ALL BADGES FOR A USER
    // ==========================================

    @Transactional
    public List<String> evaluateBadges(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found: " + userId
                        )
                );

        List<Prediction> predictions =
                predictionRepository
                        .findByUserIdOrderByCreatedAtDesc(
                                userId
                        );

        List<String> unlockedBadges = new ArrayList<>();

        if (predictions.isEmpty()) {
            return unlockedBadges;
        }

        // Calculate prediction statistics

        int totalPredictions = predictions.size();

        long resolvedPredictions = 0;
        long correctPredictions = 0;
        long totalPoints = 0;
        long correctSixes = 0;
        long correctWickets = 0;

        Set<String> participatedMatches = new HashSet<>();

        for (Prediction prediction : predictions) {

            boolean correct = "CORRECT".equals(
                    prediction.getStatus()
            );

            boolean incorrect = "INCORRECT".equals(
                    prediction.getStatus()
            );

            if (correct || incorrect) {

                resolvedPredictions++;

                totalPoints += prediction.getPoints();

                participatedMatches.add(
                        prediction.getMatchId()
                );
            }

            if (correct) {

                correctPredictions++;

                if ("SIX".equals(
                        prediction.getPredictedOutcome()
                )) {

                    correctSixes++;
                }

                if ("WICKET".equals(
                        prediction.getPredictedOutcome()
                )) {

                    correctWickets++;
                }
            }
        }

        double accuracy = resolvedPredictions == 0
                ? 0.0
                : correctPredictions * 100.0
                / resolvedPredictions;

        int longestStreak =
                calculateLongestStreak(predictions);

        // ======================================
        // CHECK ACHIEVEMENT CONDITIONS
        // ======================================

        for (Badge badge :
                badgeRepository
                        .findAllByOrderByDisplayOrderAsc()) {

            if (userBadgeRepository
                    .existsByUser_IdAndBadge_Id(
                            userId,
                            badge.getId()
                    )) {

                continue;
            }

            int threshold = badge.getThreshold();

            boolean eligible = switch (badge.getId()) {

                case "FIRST_BLOOD",
                     "SHARP_SHOOTER" ->
                        correctPredictions >= threshold;

                case "ON_FIRE" ->
                        longestStreak >= threshold;

                case "PREDICTION_KING" ->
                        totalPoints >= threshold;

                case "QUICK_THINKER" ->
                        totalPredictions >= threshold;

                case "CRICKET_EXPERT" ->
                        resolvedPredictions >= 20
                                && accuracy >= threshold;

                case "SIX_MASTER" ->
                        correctSixes >= threshold;

                case "WICKET_HUNTER" ->
                        correctWickets >= threshold;

                case "SERIES_CHAMPION" ->
                        hasCompletedSeries(
                                participatedMatches
                        );

                default -> false;
            };

            if (eligible) {

                UserBadge userBadge = new UserBadge(
                        user,
                        badge,
                        Instant.now()
                );

                userBadgeRepository.save(userBadge);

                unlockedBadges.add(badge.getId());

                log.info(
                        "Badge unlocked: {} | User ID: {}",
                        badge.getName(),
                        userId
                );
            }
        }

        return unlockedBadges;
    }

    // ==========================================
    // CALCULATE LONGEST CORRECT PREDICTION STREAK
    // ==========================================

    private int calculateLongestStreak(
            List<Prediction> predictions
    ) {

        List<Prediction> chronologicalPredictions =
                new ArrayList<>(predictions);

        chronologicalPredictions.sort(
                Comparator
                        .comparing(Prediction::getCreatedAt)
                        .thenComparing(Prediction::getId)
        );

        int currentStreak = 0;
        int longestStreak = 0;

        for (Prediction prediction :
                chronologicalPredictions) {

            if ("CORRECT".equals(
                    prediction.getStatus()
            )) {

                currentStreak++;

                longestStreak = Math.max(
                        longestStreak,
                        currentStreak
                );

            } else if ("INCORRECT".equals(
                    prediction.getStatus()
            )) {

                currentStreak = 0;
            }
        }

        return longestStreak;
    }

    // ==========================================
    // CHECK COMPLETED SERIES PARTICIPATION
    // ==========================================

    private boolean hasCompletedSeries(
            Set<String> participatedMatches
    ) {

        for (Match match :
                matchRepository.findAllById(
                        participatedMatches
                )) {

            if (match.getSeries() != null
                    && "COMPLETED".equals(
                    match.getSeries().getStatus()
            )) {

                return true;
            }
        }

        return false;
    }
}
