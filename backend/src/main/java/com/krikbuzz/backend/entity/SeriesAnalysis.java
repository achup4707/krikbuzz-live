
package com.krikbuzz.backend.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "series_analysis",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_series_analysis_progress",
                        columnNames = {
                                "series_id",
                                "completed_matches"
                        }
                )
        }
)
public class SeriesAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "series_id", nullable = false)
    private String seriesId;

    @Column(nullable = false)
    private String seriesName;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 4000)
    private String analysis;

    @Column(nullable = false)
    private String source;

    @Column(name = "completed_matches", nullable = false)
    private int completedMatches;

    private int totalMatches;

    private String leadingTeam;

    private String winner;

    private String leadingRunScorer;

    private int leadingRuns;

    private String leadingWicketTaker;

    private int leadingWickets;

    @Column(nullable = false)
    private Instant createdAt;

    public SeriesAnalysis() {
    }

    public Long getId() {
        return id;
    }

    public String getSeriesId() {
        return seriesId;
    }

    public void setSeriesId(String seriesId) {
        this.seriesId = seriesId;
    }

    public String getSeriesName() {
        return seriesName;
    }

    public void setSeriesName(String seriesName) {
        this.seriesName = seriesName;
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

    public int getCompletedMatches() {
        return completedMatches;
    }

    public void setCompletedMatches(
            int completedMatches
    ) {
        this.completedMatches = completedMatches;
    }

    public int getTotalMatches() {
        return totalMatches;
    }

    public void setTotalMatches(int totalMatches) {
        this.totalMatches = totalMatches;
    }

    public String getLeadingTeam() {
        return leadingTeam;
    }

    public void setLeadingTeam(String leadingTeam) {
        this.leadingTeam = leadingTeam;
    }

    public String getWinner() {
        return winner;
    }

    public void setWinner(String winner) {
        this.winner = winner;
    }

    public String getLeadingRunScorer() {
        return leadingRunScorer;
    }

    public void setLeadingRunScorer(
            String leadingRunScorer
    ) {
        this.leadingRunScorer = leadingRunScorer;
    }

    public int getLeadingRuns() {
        return leadingRuns;
    }

    public void setLeadingRuns(int leadingRuns) {
        this.leadingRuns = leadingRuns;
    }

    public String getLeadingWicketTaker() {
        return leadingWicketTaker;
    }

    public void setLeadingWicketTaker(
            String leadingWicketTaker
    ) {
        this.leadingWicketTaker = leadingWicketTaker;
    }

    public int getLeadingWickets() {
        return leadingWickets;
    }

    public void setLeadingWickets(int leadingWickets) {
        this.leadingWickets = leadingWickets;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
