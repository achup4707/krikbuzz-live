package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.LeaderboardEntry;
import com.krikbuzz.backend.entity.Prediction;
import com.krikbuzz.backend.entity.User;
import com.krikbuzz.backend.repository.PredictionRepository;
import com.krikbuzz.backend.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class LeaderboardService {

    private final PredictionRepository predictionRepository;
    private final UserRepository userRepository;

    public LeaderboardService(
            PredictionRepository predictionRepository,
            UserRepository userRepository) {

        this.predictionRepository = predictionRepository;
        this.userRepository = userRepository;
    }

    public List<LeaderboardEntry> getLeaderboard() {

        List<Prediction> predictions =
                predictionRepository.findByStatusIn(
                        List.of("CORRECT", "INCORRECT"));

        Map<Long, long[]> stats = new HashMap<>();

        // Calculate statistics for each user
        for (Prediction prediction : predictions) {

            Long userId = prediction.getUserId();

            stats.putIfAbsent(userId, new long[3]);

            long[] userStats = stats.get(userId);

            userStats[0]++;

            if ("CORRECT".equals(prediction.getStatus())) {
                userStats[1]++;
            }

            userStats[2] += prediction.getPoints();
        }

        List<LeaderboardEntry> leaderboard = new ArrayList<>();

        // Create leaderboard entries
        for (Long userId : stats.keySet()) {

            User user = userRepository.findById(userId)
                    .orElse(null);

            if (user == null) {
                continue;
            }

            long[] userStats = stats.get(userId);

            double accuracy =
                    (userStats[1] * 100.0) / userStats[0];

            accuracy = Math.round(accuracy * 100.0) / 100.0;

            leaderboard.add(new LeaderboardEntry(
                    0,
                    userId,
                    user.getUsername(),
                    userStats[0],
                    userStats[1],
                    userStats[2],
                    accuracy
            ));
        }

        // Sort by highest points first
        leaderboard.sort(
                Comparator.comparingLong(
                                LeaderboardEntry::totalPoints)
                        .reversed()
                        .thenComparing(
                                LeaderboardEntry::userId)
        );

        List<LeaderboardEntry> rankedLeaderboard =
                new ArrayList<>();

        // Assign ranks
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
