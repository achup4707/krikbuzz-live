package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.BattingScorecard;
import com.krikbuzz.backend.dto.BowlingScorecard;
import com.krikbuzz.backend.dto.InningsScorecard;
import com.krikbuzz.backend.dto.MatchScorecard;

import com.krikbuzz.backend.entity.*;
import com.krikbuzz.backend.repository.*;
import com.krikbuzz.backend.util.CricketRules;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.util.List;

@Service
public class ScorecardService {

    private final MatchRepository matchRepository;
    private final InningsRepository inningsRepository;
    private final BattingStatsRepository battingStatsRepository;
    private final BowlingStatsRepository bowlingStatsRepository;
    private final TeamRepository teamRepository;

    public ScorecardService(
            MatchRepository matchRepository,
            InningsRepository inningsRepository,
            BattingStatsRepository battingStatsRepository,
            BowlingStatsRepository bowlingStatsRepository,
            TeamRepository teamRepository
    ) {
        this.matchRepository = matchRepository;
        this.inningsRepository = inningsRepository;
        this.battingStatsRepository = battingStatsRepository;
        this.bowlingStatsRepository = bowlingStatsRepository;
        this.teamRepository = teamRepository;
    }

    // Retrieve the complete match scorecard
    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public MatchScorecard getMatchScorecard(String matchId) {

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Match not found"));

        Team team1 = teamRepository.findByName(match.getTeam1())
                .orElseThrow(() ->
                        new IllegalArgumentException("Team 1 not found"));

        Team team2 = teamRepository.findByName(match.getTeam2())
                .orElseThrow(() ->
                        new IllegalArgumentException("Team 2 not found"));

        List<InningsScorecard> inningsScorecards =
                inningsRepository
                        .findByMatch_IdOrderByInningsNumberAsc(matchId)
                        .stream()
                        .map(this::buildInningsScorecard)
                        .toList();

        Series series = match.getSeries();

        Player playerOfMatch = match.getPlayerOfMatch();

        return new MatchScorecard(

                match.getId(),

                series != null ? series.getId() : null,
                series != null ? series.getName() : null,
                match.getMatchNumber(),

                team1.getId(),
                team1.getName(),
                team1.getShortName(),
                team1.getFlagCode(),

                team2.getId(),
                team2.getName(),
                team2.getShortName(),
                team2.getFlagCode(),

                match.getVenue(),
                match.getStatus(),

                match.getScheduledAt(),
                match.getStartedAt(),
                match.getCompletedAt(),

                match.getTotalOvers(),
                match.getCurrentInnings(),
                match.getTotalDeliveries(),
                match.getTarget(),

                match.getWinner(),
                match.getWinningMargin(),
                match.getResult(),

                playerOfMatch != null
                        ? playerOfMatch.getId() : null,

                playerOfMatch != null
                        ? playerOfMatch.getName() : null,

                playerOfMatch != null
                        ? playerOfMatch.getImageUrl() : null,

                inningsScorecards
        );
    }

    // Retrieve a specific innings scorecard
    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public InningsScorecard getInningsScorecard(
            String matchId,
            int inningsNumber
    ) {

        Innings innings = inningsRepository
                .findByMatch_IdAndInningsNumber(
                        matchId,
                        inningsNumber
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Innings not found"
                        ));

        return buildInningsScorecard(innings);
    }

    // Build the complete innings scorecard
    private InningsScorecard buildInningsScorecard(
            Innings innings
    ) {

        Team battingTeam = innings.getBattingTeam();
        Team bowlingTeam = innings.getBowlingTeam();

        boolean isLive =
                CricketRules.LIVE.equals(innings.getStatus());

        List<BattingScorecard> batting =
                battingStatsRepository
                        .findByInnings_IdOrderByBattingPositionAsc(
                                innings.getId()
                        )
                        .stream()
                        .map(stats ->
                                buildBattingScorecard(
                                        stats,
                                        innings,
                                        isLive
                                ))
                        .toList();

        List<BowlingScorecard> bowling =
                bowlingStatsRepository
                        .findByInnings_Id(innings.getId())
                        .stream()
                        .sorted((a, b) -> {

                            int wicketsComparison =
                                    Integer.compare(
                                            b.getWickets(),
                                            a.getWickets()
                                    );

                            if (wicketsComparison != 0) {
                                return wicketsComparison;
                            }

                            int runsComparison = Integer.compare(
                                    a.getRuns(),
                                    b.getRuns()
                            );

                            if (runsComparison != 0) {
                                return runsComparison;
                            }

                            return a.getPlayer().getId()
                                    .compareTo(
                                            b.getPlayer().getId()
                                    );
                        })
                        .map(stats ->
                                buildBowlingScorecard(
                                        stats,
                                        innings,
                                        isLive
                                ))
                        .toList();

        int ballsRemaining = isLive
                ? CricketRules.calculateBallsRemaining(
                innings.getTotalOvers(),
                innings.getBalls()
        )
                : 0;

        int runsRequired = innings.getTarget() > 0
                ? CricketRules.calculateRunsRequired(
                innings.getTarget(),
                innings.getRuns()
        )
                : 0;

        double runRate =
                CricketRules.calculateRunRate(
                        innings.getRuns(),
                        innings.getBalls()
                );

        double requiredRunRate = isLive
                && innings.getTarget() > 0
                ? CricketRules.calculateRequiredRunRate(
                runsRequired,
                ballsRemaining
        )
                : 0.0;

        int battingRuns = batting.stream()
                .mapToInt(BattingScorecard::runs)
                .sum();

        int extras = innings.getRuns() - battingRuns;

        return new InningsScorecard(

                innings.getInningsNumber(),

                battingTeam.getId(),
                battingTeam.getName(),
                battingTeam.getShortName(),
                battingTeam.getFlagCode(),

                bowlingTeam.getId(),
                bowlingTeam.getName(),
                bowlingTeam.getShortName(),
                bowlingTeam.getFlagCode(),

                innings.getRuns(),
                innings.getWickets(),
                innings.getBalls(),

                CricketRules.formatOvers(
                        innings.getBalls()
                ),

                innings.getTotalOvers(),

                extras,
                innings.getTarget(),

                runRate,
                requiredRunRate,

                runsRequired,
                ballsRemaining,

                innings.getStatus(),

                batting,
                bowling
        );
    }

    // Convert batting statistics into a DTO
    private BattingScorecard buildBattingScorecard(
            BattingStats stats,
            Innings innings,
            boolean isLive
    ) {

        Player player = stats.getPlayer();

        boolean striker = isLive
                && isSamePlayer(
                player,
                innings.getStriker()
        );

        boolean nonStriker = isLive
                && isSamePlayer(
                player,
                innings.getNonStriker()
        );

        return new BattingScorecard(

                player.getId(),
                player.getName(),
                player.getImageUrl(),

                stats.getBattingPosition(),

                stats.getRuns(),
                stats.getBalls(),
                stats.getFours(),
                stats.getSixes(),

                stats.getStrikeRate(),

                stats.isHasBatted(),
                stats.isDismissed(),

                stats.getDismissalType(),

                stats.getDismissedBy() != null
                        ? stats.getDismissedBy().getName()
                        : null,

                striker,
                nonStriker,

                player.isCaptain(),
                player.isWicketKeeper()
        );
    }

    // Convert bowling statistics into a DTO
    private BowlingScorecard buildBowlingScorecard(
            BowlingStats stats,
            Innings innings,
            boolean isLive
    ) {

        Player player = stats.getPlayer();

        boolean currentBowler = isLive
                && isSamePlayer(
                player,
                innings.getCurrentBowler()
        );

        return new BowlingScorecard(

                player.getId(),
                player.getName(),
                player.getImageUrl(),

                stats.getOvers(),
                stats.getBalls(),
                stats.getMaidens(),
                stats.getRuns(),
                stats.getWickets(),

                stats.getDotBalls(),
                stats.getFours(),
                stats.getSixes(),

                stats.getEconomy(),
                stats.getBowlingAverage(),
                stats.getBowlingStrikeRate(),

                currentBowler,
                player.isCaptain()
        );
    }

    // Safely compare two players
    private boolean isSamePlayer(
            Player first,
            Player second
    ) {

        return first != null
                && second != null
                && first.getId().equals(second.getId());
    }
}