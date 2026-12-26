
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.Prediction;

import com.krikbuzz.backend.repository.BadgeRepository;
import com.krikbuzz.backend.repository.PredictionRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class BadgeAutomationService {

    private static final Logger log =
            LoggerFactory.getLogger(
                    BadgeAutomationService.class
            );

    private final BadgeRepository badgeRepository;
    private final PredictionRepository predictionRepository;
    private final BadgeEvaluationService badgeEvaluationService;

    public BadgeAutomationService(
            BadgeRepository badgeRepository,
            PredictionRepository predictionRepository,
            BadgeEvaluationService badgeEvaluationService
    ) {

        this.badgeRepository = badgeRepository;
        this.predictionRepository = predictionRepository;
        this.badgeEvaluationService = badgeEvaluationService;
    }

    // ==========================================
    // AUTOMATIC ACHIEVEMENT EVALUATION
    // ==========================================

    @Scheduled(
            fixedDelay = 5000,
            initialDelay = 10000
    )
    public synchronized void evaluateUserAchievements() {

        try {

            // Wait until badge definitions are available

            if (badgeRepository.count() < 9) {
                return;
            }

            List<Prediction> predictions =
                    predictionRepository.findByStatusIn(
                            List.of(
                                    "PENDING",
                                    "CORRECT",
                                    "INCORRECT"
                            )
                    );

            Set<Long> userIds = new HashSet<>();

            // Collect unique participating users

            for (Prediction prediction : predictions) {

                if (prediction.getUserId() != null) {

                    userIds.add(
                            prediction.getUserId()
                    );
                }
            }

            // Evaluate each user independently

            for (Long userId : userIds) {

                try {

                    List<String> unlockedBadges =
                            badgeEvaluationService
                                    .evaluateBadges(userId);

                    if (!unlockedBadges.isEmpty()) {

                        log.info(
                                "Automatic badge evaluation: "
                                        + "User ID: {}, "
                                        + "New achievements: {}",
                                userId,
                                unlockedBadges
                        );
                    }

                } catch (Exception exception) {

                    log.warn(
                            "Badge evaluation failed "
                                    + "for user {}: {}",
                            userId,
                            exception.getMessage()
                    );
                }
            }

        } catch (Exception exception) {

            log.error(
                    "Automatic badge evaluation failed",
                    exception
            );
        }
    }
}
