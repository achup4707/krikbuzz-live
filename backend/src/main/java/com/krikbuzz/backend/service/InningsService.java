package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.*;
import com.krikbuzz.backend.repository.*;
import com.krikbuzz.backend.util.CricketRules;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InningsService {

    private final InningsRepository inningsRepository;
    private final PlayerRepository playerRepository;
    private final BattingStatsRepository battingStatsRepository;
    private final BowlingStatsRepository bowlingStatsRepository;

    public InningsService(
            InningsRepository inningsRepository,
            PlayerRepository playerRepository,
            BattingStatsRepository battingStatsRepository,
            BowlingStatsRepository bowlingStatsRepository) {

        this.inningsRepository = inningsRepository;
        this.playerRepository = playerRepository;
        this.battingStatsRepository = battingStatsRepository;
        this.bowlingStatsRepository = bowlingStatsRepository;
    }

    @Transactional
    public Innings initializeInnings(
            Match match,
            int inningsNumber,
            Team battingTeam,
            Team bowlingTeam,
            int target) {

        // Prevent duplicate innings
        if (inningsRepository.existsByMatch_IdAndInningsNumber(
                match.getId(), inningsNumber)) {

            throw new IllegalStateException(
                    "Innings already initialized"
            );
        }

        // Retrieve the batting team's playing XI
        List<Player> batters = getPlayingXI(
                battingTeam.getId()
        );

        // Retrieve the bowling team's playing XI
        List<Player> bowlingPlayers = getPlayingXI(
                bowlingTeam.getId()
        );

        // Select eligible bowlers
        List<Player> bowlers = bowlingPlayers.stream()
                .filter(this::isEligibleBowler)
                .toList();

        if (bowlers.size() < 5) {
            throw new IllegalStateException(
                    "At least five eligible bowlers are required"
            );
        }

        // Create the innings
        Innings innings = new Innings();

        innings.setMatch(match);
        innings.setInningsNumber(inningsNumber);
        innings.setBattingTeam(battingTeam);
        innings.setBowlingTeam(bowlingTeam);

        innings.setRuns(0);
        innings.setWickets(0);
        innings.setBalls(0);
        innings.setTotalOvers(match.getTotalOvers());
        innings.setTarget(target);

        innings.setStatus(CricketRules.LIVE);

        // Select opening batsmen
        innings.setStriker(batters.get(0));
        innings.setNonStriker(batters.get(1));

        // Select opening bowler
        innings.setCurrentBowler(
                selectOpeningBowler(bowlers)
        );

        // Third batsman enters after the first wicket
        innings.setNextBatterIndex(2);

        innings = inningsRepository.save(innings);

        // Initialize individual batting statistics
        initializeBattingStats(innings, batters);

        // Initialize individual bowling statistics
        initializeBowlingStats(innings, bowlers);

        System.out.println(
                "INNINGS INITIALIZED | "
                        + match.getId()
                        + " | Innings " + inningsNumber
        );

        System.out.println(
                "Batting team: " + battingTeam.getName()
        );

        System.out.println(
                "Striker: " + innings.getStriker().getName()
        );

        System.out.println(
                "Non-striker: "
                        + innings.getNonStriker().getName()
        );

        System.out.println(
                "Opening bowler: "
                        + innings.getCurrentBowler().getName()
        );

        return innings;
    }

    public List<Player> getPlayingXI(String teamId) {

        List<Player> players = playerRepository
                .findByTeam_IdAndPlayingXITrueOrderByBattingOrderAsc(
                        teamId
                );

        if (players.size() != CricketRules.PLAYING_XI) {

            throw new IllegalStateException(
                    "Invalid playing XI for team: " + teamId
            );
        }

        return players;
    }

    public boolean isEligibleBowler(Player player) {

        return CricketRules.BOWLER.equals(player.getRole())
                || CricketRules.ALL_ROUNDER.equals(
                player.getRole()
        );
    }

    private Player selectOpeningBowler(
            List<Player> bowlers) {

        // Prefer a specialist pace bowler
        return bowlers.stream()
                .filter(player ->
                        CricketRules.BOWLER.equals(
                                player.getRole()
                        ))
                .filter(player ->
                        player.getBowlingStyle() != null
                                && player.getBowlingStyle()
                                .toLowerCase()
                                .contains("fast"))
                .findFirst()
                .orElse(bowlers.get(0));
    }

    private void initializeBattingStats(
            Innings innings,
            List<Player> batters) {

        for (int i = 0; i < batters.size(); i++) {

            BattingStats stats = new BattingStats();

            stats.setInnings(innings);
            stats.setPlayer(batters.get(i));

            stats.setBattingPosition(i + 1);

            stats.setRuns(0);
            stats.setBalls(0);
            stats.setFours(0);
            stats.setSixes(0);

            // Only the opening pair has entered
            stats.setHasBatted(i < 2);

            stats.setDismissed(false);

            battingStatsRepository.save(stats);
        }
    }

    private void initializeBowlingStats(
            Innings innings,
            List<Player> bowlers) {

        for (Player player : bowlers) {

            BowlingStats stats = new BowlingStats();

            stats.setInnings(innings);
            stats.setPlayer(player);

            stats.setBalls(0);
            stats.setMaidens(0);
            stats.setRuns(0);
            stats.setWickets(0);
            stats.setDotBalls(0);
            stats.setFours(0);
            stats.setSixes(0);
            stats.setCurrentOverRuns(0);

            bowlingStatsRepository.save(stats);
        }
    }

    @Transactional(readOnly = true)
    public Innings getInnings(
            String matchId,
            int inningsNumber) {

        return inningsRepository
                .findByMatch_IdAndInningsNumber(
                        matchId, inningsNumber
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Innings not found"
                        ));
    }
}