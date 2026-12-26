
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.SeriesBattingStats;
import com.krikbuzz.backend.dto.SeriesBowlingStats;
import com.krikbuzz.backend.entity.BattingStats;
import com.krikbuzz.backend.entity.BowlingStats;
import com.krikbuzz.backend.entity.Player;
import com.krikbuzz.backend.entity.Team;
import com.krikbuzz.backend.repository.BattingStatsRepository;
import com.krikbuzz.backend.repository.BowlingStatsRepository;
import com.krikbuzz.backend.repository.SeriesRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SeriesStatisticsService {

    private final BattingStatsRepository battingStatsRepository;
    private final BowlingStatsRepository bowlingStatsRepository;
    private final SeriesRepository seriesRepository;

    public SeriesStatisticsService(
            BattingStatsRepository battingStatsRepository,
            BowlingStatsRepository bowlingStatsRepository,
            SeriesRepository seriesRepository
    ) {
        this.battingStatsRepository = battingStatsRepository;
        this.bowlingStatsRepository = bowlingStatsRepository;
        this.seriesRepository = seriesRepository;
    }

    // ==========================================
    // SERIES BATTING STATISTICS
    // ==========================================

    public List<SeriesBattingStats> getSeriesBattingStats(
            String seriesId
    ) {

        validateSeries(seriesId);

        List<BattingStats> records =
                battingStatsRepository
                        .findByInnings_Match_Series_Id(seriesId);

        // Group batting records by player
        Map<String, List<BattingStats>> grouped =
                records.stream()
                        .filter(BattingStats::isHasBatted)
                        .collect(
                                Collectors.groupingBy(
                                        stat -> stat.getPlayer().getId()
                                )
                        );

        List<SeriesBattingStats> results =
                new ArrayList<>();

        for (List<BattingStats> playerRecords
                : grouped.values()) {

            results.add(
                    calculateBattingStats(playerRecords)
            );
        }

        // Rank by runs, strike rate and player name
        results.sort(
                Comparator.comparingInt(
                                SeriesBattingStats::totalRuns
                        ).reversed()
                        .thenComparing(
                                Comparator.comparingDouble(
                                        SeriesBattingStats::strikeRate
                                ).reversed()
                        )
                        .thenComparing(
                                SeriesBattingStats::playerName
                        )
                        .thenComparing(
                                SeriesBattingStats::playerId
                        )
        );

        List<SeriesBattingStats> ranked =
                new ArrayList<>();

        for (int i = 0; i < results.size(); i++) {

            SeriesBattingStats s = results.get(i);

            ranked.add(
                    new SeriesBattingStats(
                            i + 1,
                            s.playerId(),
                            s.playerName(),
                            s.imageUrl(),
                            s.teamId(),
                            s.teamName(),
                            s.teamShortName(),
                            s.teamFlagCode(),
                            s.matches(),
                            s.innings(),
                            s.notOuts(),
                            s.totalRuns(),
                            s.totalBalls(),
                            s.highestScore(),
                            s.highestScoreNotOut(),
                            s.fours(),
                            s.sixes(),
                            s.fifties(),
                            s.hundreds(),
                            s.ducks(),
                            s.battingAverage(),
                            s.strikeRate()
                    )
            );
        }

        return ranked;
    }

    private SeriesBattingStats calculateBattingStats(
            List<BattingStats> records
    ) {

        Player player = records.get(0).getPlayer();
        Team team = player.getTeam();

        int matches = (int) records.stream()
                .map(stat ->
                        stat.getInnings()
                                .getMatch()
                                .getId()
                )
                .distinct()
                .count();

        int innings = records.size();

        int totalRuns = 0;
        int totalBalls = 0;
        int highestScore = 0;

        int fours = 0;
        int sixes = 0;

        int fifties = 0;
        int hundreds = 0;
        int ducks = 0;
        int notOuts = 0;

        boolean highestScoreNotOut = false;

        for (BattingStats stat : records) {

            int runs = stat.getRuns();

            totalRuns += runs;
            totalBalls += stat.getBalls();

            fours += stat.getFours();
            sixes += stat.getSixes();

            if (!stat.isDismissed()) {
                notOuts++;
            }

            if (runs > highestScore) {

                highestScore = runs;
                highestScoreNotOut =
                        !stat.isDismissed();

            } else if (
                    runs == highestScore
                            && !stat.isDismissed()
            ) {

                highestScoreNotOut = true;
            }

            if (runs >= 100) {
                hundreds++;
            } else if (runs >= 50) {
                fifties++;
            }

            if (runs == 0 && stat.isDismissed()) {
                ducks++;
            }
        }

        int dismissals = innings - notOuts;

        Double battingAverage = dismissals == 0
                ? null
                : roundTwoDecimals(
                (double) totalRuns / dismissals
        );

        double strikeRate = totalBalls == 0
                ? 0.0
                : roundTwoDecimals(
                totalRuns * 100.0 / totalBalls
        );

        return new SeriesBattingStats(
                0,
                player.getId(),
                player.getName(),
                player.getImageUrl(),
                team.getId(),
                team.getName(),
                team.getShortName(),
                team.getFlagCode(),
                matches,
                innings,
                notOuts,
                totalRuns,
                totalBalls,
                highestScore,
                highestScoreNotOut,
                fours,
                sixes,
                fifties,
                hundreds,
                ducks,
                battingAverage,
                strikeRate
        );
    }

    // ==========================================
    // SERIES BOWLING STATISTICS
    // ==========================================

    public List<SeriesBowlingStats> getSeriesBowlingStats(
            String seriesId
    ) {

        validateSeries(seriesId);

        List<BowlingStats> records =
                bowlingStatsRepository
                        .findByInnings_Match_Series_Id(seriesId);

        // Group bowling records by player
        Map<String, List<BowlingStats>> grouped =
                records.stream()
                        .filter(stat -> stat.getBalls() > 0)
                        .collect(
                                Collectors.groupingBy(
                                        stat -> stat.getPlayer().getId()
                                )
                        );

        List<SeriesBowlingStats> results =
                new ArrayList<>();

        for (List<BowlingStats> playerRecords
                : grouped.values()) {

            results.add(
                    calculateBowlingStats(playerRecords)
            );
        }

        // Rank by wickets, average and economy
        results.sort(
                Comparator.comparingInt(
                                SeriesBowlingStats::totalWickets
                        ).reversed()
                        .thenComparing(
                                SeriesBowlingStats::bowlingAverage,
                                Comparator.nullsLast(
                                        Comparator.naturalOrder()
                                )
                        )
                        .thenComparingDouble(
                                SeriesBowlingStats::economy
                        )
                        .thenComparing(
                                SeriesBowlingStats::playerName
                        )
                        .thenComparing(
                                SeriesBowlingStats::playerId
                        )
        );

        List<SeriesBowlingStats> ranked =
                new ArrayList<>();

        for (int i = 0; i < results.size(); i++) {

            SeriesBowlingStats s = results.get(i);

            ranked.add(
                    new SeriesBowlingStats(
                            i + 1,
                            s.playerId(),
                            s.playerName(),
                            s.imageUrl(),
                            s.teamId(),
                            s.teamName(),
                            s.teamShortName(),
                            s.teamFlagCode(),
                            s.matches(),
                            s.innings(),
                            s.totalBalls(),
                            s.totalOvers(),
                            s.maidens(),
                            s.totalRuns(),
                            s.totalWickets(),
                            s.dotBalls(),
                            s.foursConceded(),
                            s.sixesConceded(),
                            s.bestBowlingWickets(),
                            s.bestBowlingRuns(),
                            s.bestBowlingFigures(),
                            s.fourWicketHauls(),
                            s.fiveWicketHauls(),
                            s.bowlingAverage(),
                            s.economy(),
                            s.bowlingStrikeRate(),
                            s.dotBallPercentage()
                    )
            );
        }

        return ranked;
    }

    private SeriesBowlingStats calculateBowlingStats(
            List<BowlingStats> records
    ) {

        Player player = records.get(0).getPlayer();
        Team team = player.getTeam();

        int matches = (int) records.stream()
                .map(stat ->
                        stat.getInnings()
                                .getMatch()
                                .getId()
                )
                .distinct()
                .count();

        int innings = records.size();

        int totalBalls = 0;
        int totalRuns = 0;
        int totalWickets = 0;

        int maidens = 0;
        int dotBalls = 0;
        int foursConceded = 0;
        int sixesConceded = 0;

        int bestWickets = -1;
        int bestRuns = Integer.MAX_VALUE;

        int fourWicketHauls = 0;
        int fiveWicketHauls = 0;

        for (BowlingStats stat : records) {

            totalBalls += stat.getBalls();
            totalRuns += stat.getRuns();
            totalWickets += stat.getWickets();

            maidens += stat.getMaidens();
            dotBalls += stat.getDotBalls();

            foursConceded += stat.getFours();
            sixesConceded += stat.getSixes();

            int wickets = stat.getWickets();
            int runs = stat.getRuns();

            // Determine best bowling performance
            if (wickets > bestWickets
                    || (wickets == bestWickets
                    && runs < bestRuns)) {

                bestWickets = wickets;
                bestRuns = runs;
            }

            if (wickets >= 5) {
                fiveWicketHauls++;
            } else if (wickets == 4) {
                fourWicketHauls++;
            }
        }

        String totalOvers =
                (totalBalls / 6)
                        + "."
                        + (totalBalls % 6);

        String bestBowlingFigures =
                bestWickets + "/" + bestRuns;

        Double bowlingAverage = totalWickets == 0
                ? null
                : roundTwoDecimals(
                (double) totalRuns / totalWickets
        );

        double economy = totalBalls == 0
                ? 0.0
                : roundTwoDecimals(
                totalRuns * 6.0 / totalBalls
        );

        Double bowlingStrikeRate = totalWickets == 0
                ? null
                : roundTwoDecimals(
                (double) totalBalls / totalWickets
        );

        double dotBallPercentage = totalBalls == 0
                ? 0.0
                : roundTwoDecimals(
                dotBalls * 100.0 / totalBalls
        );

        return new SeriesBowlingStats(
                0,
                player.getId(),
                player.getName(),
                player.getImageUrl(),
                team.getId(),
                team.getName(),
                team.getShortName(),
                team.getFlagCode(),
                matches,
                innings,
                totalBalls,
                totalOvers,
                maidens,
                totalRuns,
                totalWickets,
                dotBalls,
                foursConceded,
                sixesConceded,
                bestWickets,
                bestRuns,
                bestBowlingFigures,
                fourWicketHauls,
                fiveWicketHauls,
                bowlingAverage,
                economy,
                bowlingStrikeRate,
                dotBallPercentage
        );
    }

    // ==========================================
    // SERIES LEADERS
    // ==========================================

    public SeriesBattingStats getLeadingRunScorer(
            String seriesId
    ) {

        List<SeriesBattingStats> stats =
                getSeriesBattingStats(seriesId);

        return stats.isEmpty()
                ? null
                : stats.get(0);
    }

    public SeriesBowlingStats getLeadingWicketTaker(
            String seriesId
    ) {

        List<SeriesBowlingStats> stats =
                getSeriesBowlingStats(seriesId);

        return stats.isEmpty()
                || stats.get(0).totalWickets() == 0
                ? null
                : stats.get(0);
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private void validateSeries(String seriesId) {

        if (!seriesRepository.existsById(seriesId)) {

            throw new IllegalArgumentException(
                    "Series not found"
            );
        }
    }

    private double roundTwoDecimals(double value) {

        return Math.round(value * 100.0) / 100.0;
    }
}
