package com.krikbuzz.backend.dto;

public record LeaderboardEntry(
        int rank,
        Long userId,
        String username,
        long totalPredictions,
        long correctPredictions,
        long totalPoints,
        double accuracy
) {
}