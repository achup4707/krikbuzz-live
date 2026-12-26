
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.PlayerOfMatchResponse;

import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.entity.Player;
import com.krikbuzz.backend.entity.BattingStats;
import com.krikbuzz.backend.entity.BowlingStats;

import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.BattingStatsRepository;
import com.krikbuzz.backend.repository.BowlingStatsRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Comparator;
import java.util.Objects;

@Service
public class PlayerOfMatchService {

    private final MatchRepository matchRepository;
    private final BattingStatsRepository battingStatsRepository;
    private final BowlingStatsRepository bowlingStatsRepository;

    public PlayerOfMatchService(
            MatchRepository matchRepository,
            BattingStatsRepository battingStatsRepository,
            BowlingStatsRepository bowlingStatsRepository
    ) {

        this.matchRepository = matchRepository;
        this.battingStatsRepository = battingStatsRepository;
        this.bowlingStatsRepository = bowlingStatsRepository;
    }

    // ==========================================
    // SELECT AND SAVE PLAYER OF THE MATCH
    // ==========================================

    @Transactional
    public PlayerOfMatchResponse selectPlayerOfMatch(
            String matchId
    ) {

        Match match = matchRepository
                .findByIdForUpdate(matchId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Match not found: " + matchId
                        )
                );

        if (!"COMPLETED".equals(match.getStatus())) {

            throw new IllegalStateException(
                    "Match has not been completed."
            );
        }

        PlayerImpact bestPlayer =
                calculateBestPlayer(match);

        match.setPlayerOfMatch(bestPlayer.player);

        matchRepository.save(match);

        return toResponse(match, bestPlayer);
    }

    // ==========================================
    // GET PLAYER OF THE MATCH
    // ==========================================

    @Transactional(readOnly = true)
    public PlayerOfMatchResponse getPlayerOfMatch(
            String matchId
    ) {

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Match not found: " + matchId
                        )
                );

        if (!"COMPLETED".equals(match.getStatus())) {

            throw new IllegalStateException(
                    "Player of the Match is available "
                            + "after match completion."
            );
        }

        PlayerImpact bestPlayer =
                calculateBestPlayer(match);

        return toResponse(match, bestPlayer);
    }

    // ==========================================
    // CALCULATE ALL PLAYER PERFORMANCES
    // ==========================================

    private PlayerImpact calculateBestPlayer(
            Match match
    ) {

        Map<String, PlayerImpact> impacts =
                new HashMap<>();

        // Collect batting statistics

        for (BattingStats stats :
                battingStatsRepository
                        .findByInnings_Match_Id(
                                match.getId()
                        )) {

            if (!stats.isHasBatted()) {
                continue;
            }

            Player player = stats.getPlayer();

            PlayerImpact impact =
                    impacts.computeIfAbsent(
                            player.getId(),
                            id -> new PlayerImpact(player)
                    );

            impact.battingRuns += stats.getRuns();
            impact.battingBalls += stats.getBalls();
            impact.fours += stats.getFours();
            impact.sixes += stats.getSixes();
            impact.dismissed |= stats.isDismissed();
        }

        // Collect bowling statistics

        for (BowlingStats stats :
                bowlingStatsRepository
                        .findByInnings_Match_Id(
                                match.getId()
                        )) {

            if (stats.getBalls() == 0) {
                continue;
            }

            Player player = stats.getPlayer();

            PlayerImpact impact =
                    impacts.computeIfAbsent(
                            player.getId(),
                            id -> new PlayerImpact(player)
                    );

            impact.bowlingBalls += stats.getBalls();
            impact.bowlingRuns += stats.getRuns();
            impact.bowlingWickets += stats.getWickets();
            impact.bowlingMaidens += stats.getMaidens();
            impact.dotBalls += stats.getDotBalls();
        }

        // Calculate performance impact

        for (PlayerImpact impact : impacts.values()) {

            impact.battingImpact =
                    calculateBattingImpact(impact);

            impact.bowlingImpact =
                    calculateBowlingImpact(impact);

            impact.winningTeam = Objects.equals(
                    match.getWinner(),
                    impact.player.getTeam().getName()
            );

            impact.totalImpact =
                    impact.battingImpact
                            + impact.bowlingImpact;

            if (impact.winningTeam) {

                impact.totalImpact *= 1.10;
            }
        }

        // Select highest-impact player

        return impacts.values()
                .stream()
                .sorted(
                        Comparator
                                .comparingDouble(
                                        (PlayerImpact p) ->
                                                p.totalImpact
                                )
                                .reversed()

                                .thenComparing(
                                        Comparator
                                                .comparingInt(
                                                        (PlayerImpact p) ->
                                                                p.bowlingWickets
                                                )
                                                .reversed()
                                )

                                .thenComparing(
                                        Comparator
                                                .comparingInt(
                                                        (PlayerImpact p) ->
                                                                p.battingRuns
                                                )
                                                .reversed()
                                )

                                .thenComparing(
                                        p -> p.player.getId()
                                )
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No player statistics available."
                        )
                );
    }

    // ==========================================
    // BATTING IMPACT
    // ==========================================

    private double calculateBattingImpact(
            PlayerImpact impact
    ) {

        double score =
                impact.battingRuns
                        + impact.fours
                        + impact.sixes * 2.0;

        if (impact.battingRuns >= 100) {

            score += 20;

        } else if (impact.battingRuns >= 50) {

            score += 10;
        }

        double strikeRate =
                calculateStrikeRate(impact);

        if (impact.battingBalls >= 10
                && strikeRate > 150) {

            score += 5;
        }

        return score;
    }

    // ==========================================
    // BOWLING IMPACT
    // ==========================================

    private double calculateBowlingImpact(
            PlayerImpact impact
    ) {

        double score =
                impact.bowlingWickets * 25.0
                        + impact.bowlingMaidens * 10.0
                        + impact.dotBalls * 0.5;

        double economy =
                calculateEconomy(impact);

        if (impact.bowlingBalls >= 12) {

            if (economy <= 6.0) {

                score += 10;

            } else if (economy > 10.0) {

                score -= 5;
            }
        }

        return score;
    }

    // ==========================================
    // CALCULATE STRIKE RATE AND ECONOMY
    // ==========================================

    private double calculateStrikeRate(
            PlayerImpact impact
    ) {

        if (impact.battingBalls == 0) {
            return 0.0;
        }

        return impact.battingRuns * 100.0
                / impact.battingBalls;
    }

    private double calculateEconomy(
            PlayerImpact impact
    ) {

        if (impact.bowlingBalls == 0) {
            return 0.0;
        }

        return impact.bowlingRuns * 6.0
                / impact.bowlingBalls;
    }

    // ==========================================
    // GENERATE SELECTION REASON
    // ==========================================

    private String generateReason(
            PlayerImpact impact
    ) {

        StringBuilder reason =
                new StringBuilder();

        reason.append(impact.player.getName())
                .append(
                        " achieved the highest overall "
                                + "performance impact"
                );

        if (impact.battingBalls > 0) {

            reason.append(", scoring ")
                    .append(impact.battingRuns)
                    .append(" runs from ")
                    .append(impact.battingBalls)
                    .append(" balls");
        }

        if (impact.bowlingBalls > 0) {

            reason.append(
                    impact.battingBalls > 0
                            ? " and taking "
                            : ", taking "
            );

            reason.append(impact.bowlingWickets)
                    .append(" wicket(s) for ")
                    .append(impact.bowlingRuns)
                    .append(" runs");
        }

        reason.append(".");

        if (impact.winningTeam) {

            reason.append(
                    " The performance also received "
                            + "the winning-team bonus."
            );
        }

        return reason.toString();
    }

    // ==========================================
    // CONVERT TO RESPONSE DTO
    // ==========================================

    private PlayerOfMatchResponse toResponse(
            Match match,
            PlayerImpact impact
    ) {

        Player player = impact.player;

        String bowlingOvers =
                impact.bowlingBalls / 6
                        + "."
                        + impact.bowlingBalls % 6;

        return new PlayerOfMatchResponse(

                match.getId(),

                player.getId(),
                player.getName(),
                player.getImageUrl(),

                player.getTeam().getId(),
                player.getTeam().getName(),
                player.getTeam().getFlagCode(),

                player.getRole(),

                impact.battingRuns,
                impact.battingBalls,
                impact.fours,
                impact.sixes,

                round(calculateStrikeRate(impact)),

                impact.dismissed,

                impact.bowlingBalls,
                bowlingOvers,
                impact.bowlingRuns,
                impact.bowlingWickets,
                impact.bowlingMaidens,

                round(calculateEconomy(impact)),

                round(impact.battingImpact),
                round(impact.bowlingImpact),
                round(impact.totalImpact),

                impact.winningTeam,

                generateReason(impact)
        );
    }

    private double round(double value) {

        return Math.round(value * 100.0) / 100.0;
    }

    // ==========================================
    // INTERNAL PLAYER PERFORMANCE CLASS
    // ==========================================

    private static class PlayerImpact {

        private final Player player;

        private int battingRuns;
        private int battingBalls;
        private int fours;
        private int sixes;

        private boolean dismissed;

        private int bowlingBalls;
        private int bowlingRuns;
        private int bowlingWickets;
        private int bowlingMaidens;
        private int dotBalls;

        private double battingImpact;
        private double bowlingImpact;
        private double totalImpact;

        private boolean winningTeam;

        private PlayerImpact(Player player) {

            this.player = player;
        }
    }
}
