package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.*;
import com.krikbuzz.backend.repository.*;
import com.krikbuzz.backend.util.CricketRules;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class PlayerStatsService {

    private final BattingStatsRepository battingStatsRepository;
    private final BowlingStatsRepository bowlingStatsRepository;
    private final InningsService inningsService;

    public PlayerStatsService(
            BattingStatsRepository battingStatsRepository,
            BowlingStatsRepository bowlingStatsRepository,
            InningsService inningsService) {

        this.battingStatsRepository = battingStatsRepository;
        this.bowlingStatsRepository = bowlingStatsRepository;
        this.inningsService = inningsService;
    }

    @Transactional
    public void updateAfterDelivery(
            Innings innings, BallEvent ballEvent) {

        Player batter = innings.getStriker();
        Player bowler = innings.getCurrentBowler();

        int runs = ballEvent.getRuns();
        boolean wicket = ballEvent.isWicket();

        BattingStats battingStats =
                getBattingStats(innings, batter);

        BowlingStats bowlingStats =
                getBowlingStats(innings, bowler);

        // Record players before strike rotation
        ballEvent.setBatter(batter);
        ballEvent.setNonStriker(innings.getNonStriker());
        ballEvent.setBowler(bowler);

        // Update balls faced and balls bowled
        battingStats.setBalls(
                battingStats.getBalls() + 1
        );

        bowlingStats.setBalls(
                bowlingStats.getBalls() + 1
        );

        // Update innings deliveries
        innings.setBalls(innings.getBalls() + 1);

        if (wicket) {

            processWicket(
                    innings,
                    ballEvent,
                    battingStats,
                    bowlingStats
            );

        } else {

            processRuns(
                    innings,
                    battingStats,
                    bowlingStats,
                    runs
            );
        }

        boolean overComplete =
                CricketRules.isOverComplete(
                        innings.getBalls()
                );

        // Calculate maiden overs
        if (overComplete) {

            if (bowlingStats.getCurrentOverRuns() == 0) {

                bowlingStats.setMaidens(
                        bowlingStats.getMaidens() + 1
                );
            }

            bowlingStats.setCurrentOverRuns(0);
        }

        battingStatsRepository.save(battingStats);
        bowlingStatsRepository.save(bowlingStats);

        // Check whether the innings has ended
        boolean inningsComplete =
                CricketRules.isInningsComplete(
                        innings.getBalls(),
                        innings.getWickets(),
                        innings.getTotalOvers()
                );

        boolean targetAchieved =
                innings.getInningsNumber()
                        == CricketRules.SECOND_INNINGS
                        && CricketRules.isTargetAchieved(
                        innings.getRuns(),
                        innings.getTarget()
                );

        if (inningsComplete || targetAchieved) {
            return;
        }

        // Introduce the next batter after a wicket
        if (wicket) {
            introduceNextBatter(innings);
        }

        // Rotate strike after odd runs
        if (!wicket && runs % 2 != 0) {
            rotateStrike(innings);
        }

        // Rotate strike and bowler after an over
        if (overComplete) {

            rotateStrike(innings);
            changeBowler(innings);
        }
    }

    private void processRuns(
            Innings innings,
            BattingStats battingStats,
            BowlingStats bowlingStats,
            int runs) {

        // Update team score
        innings.setRuns(
                innings.getRuns() + runs
        );

        // Update batter's runs
        battingStats.setRuns(
                battingStats.getRuns() + runs
        );

        // Update bowler's conceded runs
        bowlingStats.setRuns(
                bowlingStats.getRuns() + runs
        );

        bowlingStats.setCurrentOverRuns(
                bowlingStats.getCurrentOverRuns() + runs
        );

        if (runs == 0) {

            bowlingStats.setDotBalls(
                    bowlingStats.getDotBalls() + 1
            );

        } else if (runs == 4) {

            battingStats.setFours(
                    battingStats.getFours() + 1
            );

            bowlingStats.setFours(
                    bowlingStats.getFours() + 1
            );

        } else if (runs == 6) {

            battingStats.setSixes(
                    battingStats.getSixes() + 1
            );

            bowlingStats.setSixes(
                    bowlingStats.getSixes() + 1
            );
        }
    }

    private void processWicket(
            Innings innings,
            BallEvent ballEvent,
            BattingStats battingStats,
            BowlingStats bowlingStats) {

        Player dismissedPlayer = innings.getStriker();
        Player bowler = innings.getCurrentBowler();

        // Update team wickets
        innings.setWickets(
                innings.getWickets() + 1
        );

        // Update batting dismissal information
        battingStats.setDismissed(true);
        battingStats.setDismissalType("BOWLED");
        battingStats.setDismissedBy(bowler);

        // Update bowler's wickets
        bowlingStats.setWickets(
                bowlingStats.getWickets() + 1
        );

        // Wicket delivery has zero runs
        bowlingStats.setDotBalls(
                bowlingStats.getDotBalls() + 1
        );

        // Record dismissal information
        ballEvent.setDismissedPlayer(dismissedPlayer);
        ballEvent.setDismissalType("BOWLED");
    }

    private void introduceNextBatter(Innings innings) {

        List<Player> batters =
                inningsService.getPlayingXI(
                        innings.getBattingTeam().getId()
                );

        int nextIndex = innings.getNextBatterIndex();

        if (nextIndex >= batters.size()) {

            throw new IllegalStateException(
                    "No remaining batters"
            );
        }

        Player nextBatter = batters.get(nextIndex);

        innings.setStriker(nextBatter);

        innings.setNextBatterIndex(nextIndex + 1);

        BattingStats stats =
                getBattingStats(innings, nextBatter);

        stats.setHasBatted(true);

        battingStatsRepository.save(stats);
    }

    private void rotateStrike(Innings innings) {

        Player previousStriker = innings.getStriker();

        innings.setStriker(
                innings.getNonStriker()
        );

        innings.setNonStriker(previousStriker);
    }

    private void changeBowler(Innings innings) {

        Player previousBowler =
                innings.getCurrentBowler();

        List<BowlingStats> bowlingStats =
                bowlingStatsRepository.findByInnings_Id(
                        innings.getId()
                );

        // Select an eligible bowler who has bowled
        // the fewest deliveries so far
        BowlingStats nextBowler = bowlingStats.stream()

                // Prevent consecutive overs
                .filter(stats ->
                        !Objects.equals(
                                stats.getPlayer().getId(),
                                previousBowler.getId()
                        ))

                // Maximum four overs per bowler
                .filter(stats ->
                        stats.getBalls()
                                <= CricketRules.MAX_BOWLER_BALLS
                                - CricketRules.BALLS_PER_OVER)

                .min((a, b) -> {

                    int comparison = Integer.compare(
                            a.getBalls(),
                            b.getBalls()
                    );

                    if (comparison != 0) {
                        return comparison;
                    }

                    return a.getPlayer().getId()
                            .compareTo(
                                    b.getPlayer().getId()
                            );
                })

                .orElseThrow(() ->
                        new IllegalStateException(
                                "No eligible bowler available"
                        ));

        innings.setCurrentBowler(
                nextBowler.getPlayer()
        );
    }

    private BattingStats getBattingStats(
            Innings innings, Player player) {

        return battingStatsRepository
                .findByInnings_IdAndPlayer_Id(
                        innings.getId(),
                        player.getId()
                )
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Batting statistics not found"
                        ));
    }

    private BowlingStats getBowlingStats(
            Innings innings, Player player) {

        return bowlingStatsRepository
                .findByInnings_IdAndPlayer_Id(
                        innings.getId(),
                        player.getId()
                )
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Bowling statistics not found"
                        ));
    }
}