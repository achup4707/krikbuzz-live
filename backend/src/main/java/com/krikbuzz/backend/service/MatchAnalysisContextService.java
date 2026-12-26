
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.MatchAnalysisContext;

import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.entity.Player;
import com.krikbuzz.backend.entity.Innings;
import com.krikbuzz.backend.entity.BattingStats;
import com.krikbuzz.backend.entity.BowlingStats;
import com.krikbuzz.backend.entity.BallEvent;

import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.InningsRepository;
import com.krikbuzz.backend.repository.BattingStatsRepository;
import com.krikbuzz.backend.repository.BowlingStatsRepository;
import com.krikbuzz.backend.repository.BallEventRepository;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MatchAnalysisContextService {

    private final MatchRepository matchRepository;
    private final InningsRepository inningsRepository;
    private final BattingStatsRepository battingStatsRepository;
    private final BowlingStatsRepository bowlingStatsRepository;
    private final BallEventRepository ballEventRepository;
    private final WinProbabilityService winProbabilityService;

    public MatchAnalysisContextService(
            MatchRepository matchRepository,
            InningsRepository inningsRepository,
            BattingStatsRepository battingStatsRepository,
            BowlingStatsRepository bowlingStatsRepository,
            BallEventRepository ballEventRepository,
            WinProbabilityService winProbabilityService
    ) {

        this.matchRepository = matchRepository;
        this.inningsRepository = inningsRepository;
        this.battingStatsRepository = battingStatsRepository;
        this.bowlingStatsRepository = bowlingStatsRepository;
        this.ballEventRepository = ballEventRepository;
        this.winProbabilityService = winProbabilityService;
    }

    // ==========================================
    // COLLECT MATCH ANALYSIS CONTEXT
    // ==========================================

    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public MatchAnalysisContext buildContext(
            String matchId,
            String analysisType
    ) {

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Match not found: " + matchId
                        )
                );

        if ("UPCOMING".equals(match.getStatus())) {

            throw new IllegalStateException(
                    "Match has not started."
            );
        }

        List<BattingStats> battingStats =
                battingStatsRepository
                        .findByInnings_Match_Id(matchId);

        List<BowlingStats> bowlingStats =
                bowlingStatsRepository
                        .findByInnings_Match_Id(matchId);

        List<Innings> inningsList =
                inningsRepository
                        .findByMatch_IdOrderByInningsNumberAsc(
                                matchId
                        );

        List<BallEvent> recentBalls =
                ballEventRepository
                        .findTop6ByMatchIdOrderByBallNumberDesc(
                                matchId
                        );

        // Top batting performances

        String battingPerformances =
                battingStats.stream()

                        .filter(BattingStats::isHasBatted)

                        .sorted(
                                Comparator.comparingInt(
                                        BattingStats::getRuns
                                ).reversed()
                        )

                        .limit(4)

                        .map(stats ->
                                stats.getPlayer().getName()
                                        + " ("
                                        + stats.getPlayer()
                                        .getTeam()
                                        .getName()
                                        + "): "
                                        + stats.getRuns()
                                        + " runs from "
                                        + stats.getBalls()
                                        + " balls, "
                                        + stats.getFours()
                                        + " fours, "
                                        + stats.getSixes()
                                        + " sixes"
                        )

                        .collect(Collectors.joining("; "));

        // Top bowling performances

        String bowlingPerformances =
                bowlingStats.stream()

                        .filter(stats -> stats.getBalls() > 0)

                        .sorted(
                                Comparator.comparingInt(
                                                BowlingStats::getWickets
                                        ).reversed()

                                        .thenComparingDouble(
                                                BowlingStats::getEconomy
                                        )
                        )

                        .limit(4)

                        .map(stats ->
                                stats.getPlayer().getName()
                                        + " ("
                                        + stats.getPlayer()
                                        .getTeam()
                                        .getName()
                                        + "): "
                                        + stats.getWickets()
                                        + " wickets for "
                                        + stats.getRuns()
                                        + " runs in "
                                        + stats.getOvers()
                                        + " overs"
                        )

                        .collect(Collectors.joining("; "));

        // Recent deliveries in chronological order

        String recentDeliveries =
                recentBalls.stream()

                        .sorted(
                                Comparator.comparingInt(
                                        BallEvent::getBallNumber
                                )
                        )

                        .map(ball ->
                                "Innings "
                                        + ball.getInningsNumber()
                                        + ", over "
                                        + ball.getOverNumber()
                                        + ": "
                                        + ball.getCommentary()
                        )

                        .collect(Collectors.joining("; "));

        // Summary of both innings

        String scorecardSummary =
                inningsList.stream()

                        .map(innings ->
                                innings.getBattingTeam().getName()
                                        + ": "
                                        + innings.getRuns()
                                        + "/"
                                        + innings.getWickets()
                                        + " ("
                                        + innings.getBalls() / 6
                                        + "."
                                        + innings.getBalls() % 6
                                        + " overs), status: "
                                        + innings.getStatus()
                        )

                        .collect(Collectors.joining("; "));

        // Current win probability

        WinProbabilityService.WinProbability probability =
                winProbabilityService.calculate(match);

        // Featured player

        Player featuredPlayer = match.getPlayerOfMatch();

        if (featuredPlayer == null) {

            featuredPlayer = battingStats.stream()

                    .filter(BattingStats::isHasBatted)

                    .max(
                            Comparator.comparingInt(
                                    BattingStats::getRuns
                            )
                    )

                    .map(BattingStats::getPlayer)

                    .orElse(null);
        }

        return new MatchAnalysisContext(

                matchId,
                analysisType,
                getAnalysisTitle(analysisType),

                match.getTeam1(),
                match.getTeam2(),

                match.getStatus(),
                match.getBattingTeam(),

                match.getCurrentInnings(),
                match.getTotalDeliveries(),

                match.getRuns(),
                match.getWickets(),
                match.getOvers(),

                match.getTarget(),
                match.getRunsRequired(),
                match.getBallsRemaining(),

                match.getCurrentRunRate(),
                match.getRequiredRunRate(),

                probability.team1WinProbability(),
                probability.team2WinProbability(),

                featuredPlayer != null
                        ? featuredPlayer.getId()
                        : null,

                featuredPlayer != null
                        ? featuredPlayer.getName()
                        : null,

                battingPerformances,
                bowlingPerformances,
                recentDeliveries,

                match.getWinner(),
                match.getResult(),

                scorecardSummary
        );
    }

    // ==========================================
    // ANALYSIS TITLES
    // ==========================================

    private String getAnalysisTitle(String type) {

        return switch (type) {

            case "POWERPLAY_ANALYSIS" ->
                    "Powerplay Analysis";

            case "MID_INNINGS_ANALYSIS" ->
                    "Mid-Innings Analysis";

            case "DEATH_OVERS_ANALYSIS" ->
                    "Death Overs Preview";

            case "MOMENTUM_SHIFT" ->
                    "Match Momentum Shift";

            case "INNINGS_SUMMARY" ->
                    "Innings Summary";

            case "MATCH_SUMMARY" ->
                    "Post-Match Analysis";

            default ->
                    "Live Match Analysis";
        };
    }
}
