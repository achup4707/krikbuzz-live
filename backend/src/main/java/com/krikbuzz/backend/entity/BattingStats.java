package com.krikbuzz.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "batting_stats",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"innings_id", "player_id"}
                )
        }
)
public class BattingStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "innings_id", nullable = false)
    private Innings innings;

    @ManyToOne(optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    private int battingPosition;

    private int runs = 0;

    private int balls = 0;

    private int fours = 0;

    private int sixes = 0;

    private boolean hasBatted = false;

    private boolean dismissed = false;

    private String dismissalType;

    @ManyToOne
    @JoinColumn(name = "dismissed_by_id")
    private Player dismissedBy;

    public BattingStats() {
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

    public int getBattingPosition() {
        return battingPosition;
    }

    public void setBattingPosition(int battingPosition) {
        this.battingPosition = battingPosition;
    }

    public int getRuns() {
        return runs;
    }

    public void setRuns(int runs) {
        this.runs = runs;
    }

    public int getBalls() {
        return balls;
    }

    public void setBalls(int balls) {
        this.balls = balls;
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

    public boolean isHasBatted() {
        return hasBatted;
    }

    public void setHasBatted(boolean hasBatted) {
        this.hasBatted = hasBatted;
    }

    public boolean isDismissed() {
        return dismissed;
    }

    public void setDismissed(boolean dismissed) {
        this.dismissed = dismissed;
    }

    public String getDismissalType() {
        return dismissalType;
    }

    public void setDismissalType(String dismissalType) {
        this.dismissalType = dismissalType;
    }

    public Player getDismissedBy() {
        return dismissedBy;
    }

    public void setDismissedBy(Player dismissedBy) {
        this.dismissedBy = dismissedBy;
    }

    @Transient
    public double getStrikeRate() {

        if (balls == 0) {
            return 0.0;
        }

        return Math.round(
                (runs * 100.0 / balls) * 100
        ) / 100.0;
    }
}