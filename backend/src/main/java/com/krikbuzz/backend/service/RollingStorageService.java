package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.repository.MatchRepository;

import jakarta.persistence.EntityManager;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.List;

@Service
public class RollingStorageService {

    private static final Logger log =
            LoggerFactory.getLogger(RollingStorageService.class);

    private final MatchRepository matchRepository;
    private final EntityManager entityManager;
    private final PredictionArchiveService predictionArchiveService;

    public RollingStorageService(
            MatchRepository matchRepository,
            EntityManager entityManager,
            PredictionArchiveService predictionArchiveService) {

        this.matchRepository = matchRepository;
        this.entityManager = entityManager;
        this.predictionArchiveService = predictionArchiveService;
    }

    @Transactional(readOnly = true)
    public List<String> findExpiredMatchIds() {

        List<Match> completedMatches = matchRepository
                .findByStatus("COMPLETED")
                .stream()
                .filter(match -> match.getCompletedAt() != null)
                .sorted(
                        Comparator.comparing(Match::getCompletedAt)
                )
                .toList();

        return completedMatches.stream()
                .filter(oldMatch ->
                        completedMatches.stream()
                                .anyMatch(newMatch ->
                                        newMatch.getMatchNumber()
                                                == oldMatch.getMatchNumber()
                                                && newMatch.getCompletedAt()
                                                .isAfter(oldMatch.getCompletedAt())
                                )
                )
                .map(Match::getId)
                .toList();
    }

    @Scheduled(fixedDelay = 60000, initialDelay = 60000)
    @Transactional
    public void cleanupExpiredMatches() {

        List<String> expiredMatchIds = findExpiredMatchIds();

        for (String matchId : expiredMatchIds) {

            // Preserve lifetime statistics before deletion

            predictionArchiveService
                    .archiveMatchPredictions(matchId);

            // Delete expired ball history

            int deletedBalls = entityManager.createQuery(
                            "DELETE FROM BallEvent b " +
                                    "WHERE b.matchId = :matchId"
                    )
                    .setParameter("matchId", matchId)
                    .executeUpdate();

            // Delete expired chat messages

            int deletedMessages = entityManager.createQuery(
                            "DELETE FROM ChatMessage c " +
                                    "WHERE c.matchId = :matchId"
                    )
                    .setParameter("matchId", matchId)
                    .executeUpdate();

            if (deletedBalls > 0 || deletedMessages > 0) {

                log.info(
                        "Expired match cleaned: {} | Balls: {} | Messages: {}",
                        matchId,
                        deletedBalls,
                        deletedMessages
                );
            }
        }
    }
}