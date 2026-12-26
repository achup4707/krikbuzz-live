package com.krikbuzz.backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ball_events")
public class BallEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Existing fields

    @Column(nullable = false)
    private String matchId;

    private int ballNumber;

    private int runs;

    private boolean wicket;

    private String commentary;

    @Column(length = 1000)
    private String aiCommentary;

    private Instant timestamp;

    // New innings information

    @ManyToOne
    @JoinColumn(name = "innings_id")
    private Innings innings;

    private int inningsNumber = 1;

    private int inningsBallNumber;

    // Player information

    @ManyToOne
    @JoinColumn(name = "batter_id")
    private Player batter;

    @ManyToOne
    @JoinColumn(name = "non_striker_id")
    private Player nonStriker;

    @ManyToOne
    @JoinColumn(name = "bowler_id")
    private Player bowler;

    @ManyToOne
    @JoinColumn(name = "dismissed_player_id")
    private Player dismissedPlayer;

    private String dismissalType;

    // Score after delivery

    private int totalRuns;

    private int totalWickets;

    private int target;

    // Win probability after delivery

    private Double team1WinProbability;

    private Double team2WinProbability;

    public BallEvent() {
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

    public int getBallNumber() {
        return ballNumber;
    }

    public void setBallNumber(int ballNumber) {
        this.ballNumber = ballNumber;
    }

    public int getRuns() {
        return runs;
    }

    public void setRuns(int runs) {
        this.runs = runs;
    }

    public boolean isWicket() {
        return wicket;
    }

    public void setWicket(boolean wicket) {
        this.wicket = wicket;
    }

    public String getCommentary() {
        return commentary;
    }

    public void setCommentary(String commentary) {
        this.commentary = commentary;
    }

    public String getAiCommentary() {
        return aiCommentary;
    }

    public void setAiCommentary(String aiCommentary) {
        this.aiCommentary = aiCommentary;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public Innings getInnings() {
        return innings;
    }

    public void setInnings(Innings innings) {
        this.innings = innings;
    }

    public int getInningsNumber() {
        return inningsNumber;
    }

    public void setInningsNumber(int inningsNumber) {
        this.inningsNumber = inningsNumber;
    }

    public int getInningsBallNumber() {
        return inningsBallNumber;
    }

    public void setInningsBallNumber(int inningsBallNumber) {
        this.inningsBallNumber = inningsBallNumber;
    }

    public Player getBatter() {
        return batter;
    }

    public void setBatter(Player batter) {
        this.batter = batter;
    }

    public Player getNonStriker() {
        return nonStriker;
    }

    public void setNonStriker(Player nonStriker) {
        this.nonStriker = nonStriker;
    }

    public Player getBowler() {
        return bowler;
    }

    public void setBowler(Player bowler) {
        this.bowler = bowler;
    }

    public Player getDismissedPlayer() {
        return dismissedPlayer;
    }

    public void setDismissedPlayer(Player dismissedPlayer) {
        this.dismissedPlayer = dismissedPlayer;
    }

    public String getDismissalType() {
        return dismissalType;
    }

    public void setDismissalType(String dismissalType) {
        this.dismissalType = dismissalType;
    }

    public int getTotalRuns() {
        return totalRuns;
    }

    public void setTotalRuns(int totalRuns) {
        this.totalRuns = totalRuns;
    }

    public int getTotalWickets() {
        return totalWickets;
    }

    public void setTotalWickets(int totalWickets) {
        this.totalWickets = totalWickets;
    }

    public int getTarget() {
        return target;
    }

    public void setTarget(int target) {
        this.target = target;
    }

    public Double getTeam1WinProbability() {
        return team1WinProbability;
    }

    public void setTeam1WinProbability(
            Double team1WinProbability) {
        this.team1WinProbability = team1WinProbability;
    }

    public Double getTeam2WinProbability() {
        return team2WinProbability;
    }

    public void setTeam2WinProbability(
            Double team2WinProbability) {
        this.team2WinProbability = team2WinProbability;
    }

    @Transient
    public String getOverNumber() {

        if (inningsBallNumber <= 0) {
            return "0.0";
        }

        return ((inningsBallNumber - 1) / 6)
                + "."
                + (((inningsBallNumber - 1) % 6) + 1);
    }

    @Transient
    public String getOutcome() {

        if (wicket) {
            return "WICKET";
        }

        return switch (runs) {
            case 0 -> "DOT";
            case 1 -> "ONE";
            case 2 -> "TWO";
            case 3 -> "THREE";
            case 4 -> "FOUR";
            case 6 -> "SIX";
            default -> "OTHER";
        };
    }
}
