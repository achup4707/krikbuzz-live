package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.Badge;
import com.krikbuzz.backend.entity.UserBadge;
import com.krikbuzz.backend.entity.User;
import com.krikbuzz.backend.entity.UserPredictionStats;

import com.krikbuzz.backend.repository.BadgeRepository;
import com.krikbuzz.backend.repository.UserBadgeRepository;
import com.krikbuzz.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class BadgeEvaluationService {

    private static final Logger log =
            LoggerFactory.getLogger(
                    BadgeEvaluationService.class
            );

    private final BadgeRepository badgeRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final UserRepository userRepository;
    private final CumulativePredictionService cumulativePredictionService;

    public BadgeEvaluationService(
            BadgeRepository badgeRepository,
            UserBadgeRepository userBadgeRepository,
            UserRepository userRepository,
            CumulativePredictionService cumulativePredictionService) {

        this.badgeRepository = badgeRepository;
        this.userBadgeRepository = userBadgeRepository;
        this.userRepository = userRepository;
        this.cumulativePredictionService = cumulativePredictionService;
    }

    // Evaluate all achievements using lifetime statistics

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public List<String> evaluateBadges(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found: " + userId
                        )
                );

        UserPredictionStats stats =
                cumulativePredictionService.getUserStatistics(
                        userId
                );

        List<String> unlockedBadges = new ArrayList<>();

        if (stats.getTotalPredictions() == 0) {
            return unlockedBadges;
        }

        double accuracy =
                cumulativePredictionService.calculateAccuracy(
                        stats
                );

        // Check all available badges

        for (Badge badge :
                badgeRepository
                        .findAllByOrderByDisplayOrderAsc()) {

            // Preserve previously unlocked badges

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
                        stats.getCorrectPredictions() >= threshold;

                case "ON_FIRE" ->
                        stats.getLongestStreak() >= threshold;

                case "PREDICTION_KING" ->
                        stats.getTotalPoints() >= threshold;

                case "QUICK_THINKER" ->
                        stats.getTotalPredictions() >= threshold;

                case "CRICKET_EXPERT" ->
                        stats.getResolvedPredictions() >= 20
                                && accuracy >= threshold;

                case "SIX_MASTER" ->
                        stats.getCorrectSixes() >= threshold;

                case "WICKET_HUNTER" ->
                        stats.getCorrectWickets() >= threshold;

                case "SERIES_CHAMPION" ->
                        stats.isCompletedSeriesParticipation();

                default -> false;
            };

            // Unlock newly earned achievement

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
}