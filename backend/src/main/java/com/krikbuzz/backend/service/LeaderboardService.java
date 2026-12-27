package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.LeaderboardEntry;
import com.krikbuzz.backend.entity.User;
import com.krikbuzz.backend.entity.UserPredictionStats;
import com.krikbuzz.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class LeaderboardService {

    private final UserRepository userRepository;
    private final CumulativePredictionService cumulativePredictionService;

    public LeaderboardService(
            UserRepository userRepository,
            CumulativePredictionService cumulativePredictionService) {

        this.userRepository = userRepository;
        this.cumulativePredictionService = cumulativePredictionService;
    }

    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public List<LeaderboardEntry> getLeaderboard() {

        List<LeaderboardEntry> leaderboard = new ArrayList<>();

        List<User> users = userRepository.findAll();

        // Calculate lifetime statistics for each user

        for (User user : users) {

            UserPredictionStats stats =
                    cumulativePredictionService.getUserStatistics(
                            user.getId()
                    );

            // Skip users without resolved predictions

            if (stats.getResolvedPredictions() == 0) {
                continue;
            }

            double accuracy =
                    cumulativePredictionService.calculateAccuracy(
                            stats
                    );

            accuracy = Math.round(accuracy * 100.0) / 100.0;

            leaderboard.add(new LeaderboardEntry(
                    0,
                    user.getId(),
                    user.getUsername(),
                    stats.getResolvedPredictions(),
                    stats.getCorrectPredictions(),
                    stats.getTotalPoints(),
                    accuracy
            ));
        }

        // Sort users by lifetime points

        leaderboard.sort(
                Comparator.comparingLong(
                                LeaderboardEntry::totalPoints
                        )
                        .reversed()
                        .thenComparing(LeaderboardEntry::userId)
        );

        // Assign leaderboard ranks

        List<LeaderboardEntry> rankedLeaderboard =
                new ArrayList<>();

        for (int i = 0; i < leaderboard.size(); i++) {

            LeaderboardEntry entry = leaderboard.get(i);

            rankedLeaderboard.add(new LeaderboardEntry(
                    i + 1,
                    entry.userId(),
                    entry.username(),
                    entry.totalPredictions(),
                    entry.correctPredictions(),
                    entry.totalPoints(),
                    entry.accuracy()
            ));
        }

        return rankedLeaderboard;
    }
}