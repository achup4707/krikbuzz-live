package com.krikbuzz.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "user_prediction_stats")
public class UserPredictionStats {

    @Id
    private Long userId;

    private long totalPredictions = 0;

    private long resolvedPredictions = 0;

    private long correctPredictions = 0;

    private long totalPoints = 0;

    private long correctSixes = 0;

    private long correctWickets = 0;

    private int currentStreak = 0;

    private int longestStreak = 0;

    private boolean completedSeriesParticipation = false;

    public UserPredictionStats() {
    }

    public UserPredictionStats(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public long getTotalPredictions() {
        return totalPredictions;
    }

    public void setTotalPredictions(long totalPredictions) {
        this.totalPredictions = totalPredictions;
    }

    public long getResolvedPredictions() {
        return resolvedPredictions;
    }

    public void setResolvedPredictions(long resolvedPredictions) {
        this.resolvedPredictions = resolvedPredictions;
    }

    public long getCorrectPredictions() {
        return correctPredictions;
    }

    public void setCorrectPredictions(long correctPredictions) {
        this.correctPredictions = correctPredictions;
    }

    public long getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(long totalPoints) {
        this.totalPoints = totalPoints;
    }

    public long getCorrectSixes() {
        return correctSixes;
    }

    public void setCorrectSixes(long correctSixes) {
        this.correctSixes = correctSixes;
    }

    public long getCorrectWickets() {
        return correctWickets;
    }

    public void setCorrectWickets(long correctWickets) {
        this.correctWickets = correctWickets;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public int getLongestStreak() {
        return longestStreak;
    }

    public void setLongestStreak(int longestStreak) {
        this.longestStreak = longestStreak;
    }

    public boolean isCompletedSeriesParticipation() {
        return completedSeriesParticipation;
    }

    public void setCompletedSeriesParticipation(
            boolean completedSeriesParticipation) {

        this.completedSeriesParticipation =
                completedSeriesParticipation;
    }
}