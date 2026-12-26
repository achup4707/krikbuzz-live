package com.krikbuzz.backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "matches")
public class Match {

    @Id
    private String id;

    // Existing fields

    private String team1;

    private String team2;

    private String battingTeam;

    private String status;

    private int runs;

    private int wickets;

    private int balls;

    private int totalOvers = 20;

    // New series information

    @ManyToOne
    @JoinColumn(name = "series_id")
    private Series series;

    private int matchNumber = 1;

    private String venue;

    private Instant scheduledAt;

    private Instant startedAt;

    private Instant completedAt;

    // Innings information

    private int currentInnings = 1;

    private int totalDeliveries = 0;

    private int target = 0;

    // Match result information

    private String winner;

    private String result;

    private String winningMargin;

    @ManyToOne
    @JoinColumn(name = "player_of_match_id")
    private Player playerOfMatch;

    public Match() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTeam1() {
        return team1;
    }

    public void setTeam1(String team1) {
        this.team1 = team1;
    }

    public String getTeam2() {
        return team2;
    }

    public void setTeam2(String team2) {
        this.team2 = team2;
    }

    public String getBattingTeam() {
        return battingTeam;
    }

    public void setBattingTeam(String battingTeam) {
        this.battingTeam = battingTeam;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getRuns() {
        return runs;
    }

    public void setRuns(int runs) {
        this.runs = runs;
    }

    public int getWickets() {
        return wickets;
    }

    public void setWickets(int wickets) {
        this.wickets = wickets;
    }

    public int getBalls() {
        return balls;
    }

    public void setBalls(int balls) {
        this.balls = balls;
    }

    public int getTotalOvers() {
        return totalOvers;
    }

    public void setTotalOvers(int totalOvers) {
        this.totalOvers = totalOvers;
    }

    public Series getSeries() {
        return series;
    }

    public void setSeries(Series series) {
        this.series = series;
    }

    public int getMatchNumber() {
        return matchNumber;
    }

    public void setMatchNumber(int matchNumber) {
        this.matchNumber = matchNumber;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public Instant getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(Instant scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public int getCurrentInnings() {
        return currentInnings;
    }

    public void setCurrentInnings(int currentInnings) {
        this.currentInnings = currentInnings;
    }

    public int getTotalDeliveries() {
        return totalDeliveries;
    }

    public void setTotalDeliveries(int totalDeliveries) {
        this.totalDeliveries = totalDeliveries;
    }

    public int getTarget() {
        return target;
    }

    public void setTarget(int target) {
        this.target = target;
    }

    public String getWinner() {
        return winner;
    }

    public void setWinner(String winner) {
        this.winner = winner;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getWinningMargin() {
        return winningMargin;
    }

    public void setWinningMargin(String winningMargin) {
        this.winningMargin = winningMargin;
    }

    public Player getPlayerOfMatch() {
        return playerOfMatch;
    }

    public void setPlayerOfMatch(Player playerOfMatch) {
        this.playerOfMatch = playerOfMatch;
    }

    @Transient
    public String getOvers() {
        return (balls / 6) + "." + (balls % 6);
    }

    @Transient
    public double getCurrentRunRate() {

        if (balls == 0) {
            return 0.0;
        }

        return Math.round(
                (runs * 6.0 / balls) * 100
        ) / 100.0;
    }

    @Transient
    public int getBallsRemaining() {

        if ("COMPLETED".equals(status)) {
            return 0;
        }

        return Math.max(0, totalOvers * 6 - balls);
    }

    @Transient
    public int getRunsRequired() {

        if (currentInnings != 2) {
            return 0;
        }

        return Math.max(0, target - runs);
    }

    @Transient
    public double getRequiredRunRate() {

        if (currentInnings != 2 ||
                getBallsRemaining() == 0) {
            return 0.0;
        }

        return Math.round(
                (getRunsRequired() * 6.0 /
                        getBallsRemaining()) * 100
        ) / 100.0;
    }
}