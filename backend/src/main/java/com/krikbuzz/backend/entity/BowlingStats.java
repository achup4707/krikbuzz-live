package com.krikbuzz.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "bowling_stats",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"innings_id", "player_id"}
                )
        }
)
public class BowlingStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "innings_id", nullable = false)
    private Innings innings;

    @ManyToOne(optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    private int balls = 0;

    private int maidens = 0;

    private int runs = 0;

    private int wickets = 0;

    private int dotBalls = 0;

    private int fours = 0;

    private int sixes = 0;

    private int currentOverRuns = 0;

    public BowlingStats() {
    }

    public Long getId() {
        return id;
    }

    public Innings getInnings() {
        return innings;
    }

    public void setInnings(Innings innings) {
        this.innings = innings;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public int getBalls() {
        return balls;
    }

    public void setBalls(int balls) {
        this.balls = balls;
    }

    public int getMaidens() {
        return maidens;
    }

    public void setMaidens(int maidens) {
        this.maidens = maidens;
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

    public int getDotBalls() {
        return dotBalls;
    }

    public void setDotBalls(int dotBalls) {
        this.dotBalls = dotBalls;
    }

    public int getFours() {
        return fours;
    }

    public void setFours(int fours) {
        this.fours = fours;
    }

    public int getSixes() {
        return sixes;
    }

    public void setSixes(int sixes) {
        this.sixes = sixes;
    }

    public int getCurrentOverRuns() {
        return currentOverRuns;
    }

    public void setCurrentOverRuns(int currentOverRuns) {
        this.currentOverRuns = currentOverRuns;
    }

    @Transient
    public String getOvers() {
        return (balls / 6) + "." + (balls % 6);
    }

    @Transient
    public double getEconomy() {

        if (balls == 0) {
            return 0.0;
        }

        return Math.round(
                (runs * 6.0 / balls) * 100
        ) / 100.0;
    }

    @Transient
    public double getBowlingAverage() {

        if (wickets == 0) {
            return 0.0;
        }

        return Math.round(
                (runs * 1.0 / wickets) * 100
        ) / 100.0;
    }

    @Transient
    public double getBowlingStrikeRate() {

        if (wickets == 0) {
            return 0.0;
        }

        return Math.round(
                (balls * 1.0 / wickets) * 100
        ) / 100.0;
    }
}