
package com.krikbuzz.backend.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "match_analysis",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_match_analysis_event",
                        columnNames = {
                                "match_id",
                                "analysis_type",
                                "ball_number"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_analysis_match",
                        columnList = "match_id, created_at"
                )
        }
)
public class MatchAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "match_id", nullable = false)
    private String matchId;

    @Column(name = "analysis_type", nullable = false)
    private String analysisType;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 4000)
    private String analysis;

    @Column(nullable = false)
    private String source;

    @Column(nullable = false)
    private int inningsNumber;

    @Column(name = "ball_number", nullable = false)
    private int ballNumber;

    private String battingTeam;

    private int runs;

    private int wickets;

    private String overs;

    private int target;

    private double currentRunRate;

    private double requiredRunRate;

    private double team1WinProbability;

    private double team2WinProbability;

    private String featuredPlayerId;

    private String featuredPlayerName;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public MatchAnalysis() {
    }

    public Long getId() {
        return id;
    }

    public String getMatchId() {
        return matchId;
    }

    public void setMatchId(String matchId) {
        this.matchId = matchId;
    }

    public String getAnalysisType() {
        return analysisType;
    }

    public void setAnalysisType(String analysisType) {
        this.analysisType = analysisType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAnalysis() {
        return analysis;
    }

    public void setAnalysis(String analysis) {
        this.analysis = analysis;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public int getInningsNumber() {
        return inningsNumber;
    }

    public void setInningsNumber(int inningsNumber) {
        this.inningsNumber = inningsNumber;
    }

    public int getBallNumber() {
        return ballNumber;
    }

    public void setBallNumber(int ballNumber) {
        this.ballNumber = ballNumber;
    }

    public String getBattingTeam() {
        return battingTeam;
    }

    public void setBattingTeam(String battingTeam) {
        this.battingTeam = battingTeam;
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

    public String getOvers() {
        return overs;
    }

    public void setOvers(String overs) {
        this.overs = overs;
    }

    public int getTarget() {
        return target;
    }

    public void setTarget(int target) {
        this.target = target;
    }

    public double getCurrentRunRate() {
        return currentRunRate;
    }

    public void setCurrentRunRate(double currentRunRate) {
        this.currentRunRate = currentRunRate;
    }

    public double getRequiredRunRate() {
        return requiredRunRate;
    }

    public void setRequiredRunRate(double requiredRunRate) {
        this.requiredRunRate = requiredRunRate;
    }

    public double getTeam1WinProbability() {
        return team1WinProbability;
    }

    public void setTeam1WinProbability(
            double team1WinProbability
    ) {
        this.team1WinProbability = team1WinProbability;
    }

    public double getTeam2WinProbability() {
        return team2WinProbability;
    }

    public void setTeam2WinProbability(
            double team2WinProbability
    ) {
        this.team2WinProbability = team2WinProbability;
    }

    public String getFeaturedPlayerId() {
        return featuredPlayerId;
    }

    public void setFeaturedPlayerId(
            String featuredPlayerId
    ) {
        this.featuredPlayerId = featuredPlayerId;
    }

    public String getFeaturedPlayerName() {
        return featuredPlayerName;
    }

    public void setFeaturedPlayerName(
            String featuredPlayerName
    ) {
        this.featuredPlayerName = featuredPlayerName;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
