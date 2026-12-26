
package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.dto.MatchFixture;
import com.krikbuzz.backend.dto.SeriesSummary;
import com.krikbuzz.backend.dto.SeriesStandings;
import com.krikbuzz.backend.dto.SeriesBattingStats;
import com.krikbuzz.backend.dto.SeriesBowlingStats;

import com.krikbuzz.backend.entity.Series;
import com.krikbuzz.backend.entity.Team;

import com.krikbuzz.backend.service.SeriesManagementService;
import com.krikbuzz.backend.service.SeriesStatisticsService;
import com.krikbuzz.backend.service.MatchSchedulingService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/series")
public class SeriesController {

    private final SeriesManagementService seriesManagementService;
    private final SeriesStatisticsService seriesStatisticsService;
    private final MatchSchedulingService matchSchedulingService;

    public SeriesController(
            SeriesManagementService seriesManagementService,
            SeriesStatisticsService seriesStatisticsService,
            MatchSchedulingService matchSchedulingService
    ) {

        this.seriesManagementService = seriesManagementService;
        this.seriesStatisticsService = seriesStatisticsService;
        this.matchSchedulingService = matchSchedulingService;
    }

    // Retrieve all series
    @GetMapping
    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public List<SeriesSummary> getAllSeries() {

        return seriesManagementService
                .getAllSeries()
                .stream()
                .map(this::buildSummary)
                .toList();
    }

    // Retrieve complete series summary
    @GetMapping("/{seriesId}")
    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public ResponseEntity<?> getSeries(
            @PathVariable String seriesId
    ) {

        try {

            Series series =
                    seriesManagementService
                            .getSeriesById(seriesId);

            return ResponseEntity.ok(
                    buildSummary(series)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(404)
                    .body(Map.of(
                            "message", e.getMessage()
                    ));
        }
    }

    // Retrieve series standings
    @GetMapping("/{seriesId}/standings")
    public ResponseEntity<?> getStandings(
            @PathVariable String seriesId
    ) {

        try {

            return ResponseEntity.ok(
                    seriesManagementService
                            .getSeriesStandings(seriesId)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(404)
                    .body(Map.of(
                            "message", e.getMessage()
                    ));
        }
    }

    // Retrieve series batting rankings
    @GetMapping("/{seriesId}/stats/batting")
    public ResponseEntity<?> getBattingStats(
            @PathVariable String seriesId
    ) {

        try {

            return ResponseEntity.ok(
                    seriesStatisticsService
                            .getSeriesBattingStats(seriesId)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(404)
                    .body(Map.of(
                            "message", e.getMessage()
                    ));
        }
    }

    // Retrieve series bowling rankings
    @GetMapping("/{seriesId}/stats/bowling")
    public ResponseEntity<?> getBowlingStats(
            @PathVariable String seriesId
    ) {

        try {

            return ResponseEntity.ok(
                    seriesStatisticsService
                            .getSeriesBowlingStats(seriesId)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(404)
                    .body(Map.of(
                            "message", e.getMessage()
                    ));
        }
    }

    // Retrieve series fixtures
    @GetMapping("/{seriesId}/fixtures")
    public ResponseEntity<?> getFixtures(
            @PathVariable String seriesId,
            @RequestParam(defaultValue = "ALL")
            String status
    ) {

        try {

            seriesManagementService
                    .getSeriesById(seriesId);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(404)
                    .body(Map.of(
                            "message", e.getMessage()
                    ));
        }

        try {

            return ResponseEntity.ok(
                    matchSchedulingService
                            .getSeriesFixturesByStatus(
                                    seriesId,
                                    status
                            )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message", e.getMessage()
                    ));
        }
    }

    // Build complete series summary
    private SeriesSummary buildSummary(
            Series series
    ) {

        String seriesId = series.getId();

        Team team1 = series.getTeam1();
        Team team2 = series.getTeam2();

        List<MatchFixture> fixtures =
                matchSchedulingService
                        .getSeriesFixtures(seriesId);

        List<SeriesStandings> standings =
                seriesManagementService
                        .getSeriesStandings(seriesId);

        List<SeriesBattingStats> batting =
                seriesStatisticsService
                        .getSeriesBattingStats(seriesId);

        List<SeriesBowlingStats> bowling =
                seriesStatisticsService
                        .getSeriesBowlingStats(seriesId);

        int completed = (int) fixtures.stream()
                .filter(f ->
                        "COMPLETED".equals(f.status())
                )
                .count();

        int live = (int) fixtures.stream()
                .filter(f ->
                        "LIVE".equals(f.status())
                )
                .count();

        int upcoming = (int) fixtures.stream()
                .filter(f ->
                        "UPCOMING".equals(f.status())
                )
                .count();

        int team1Wins = (int) fixtures.stream()
                .filter(f ->
                        "COMPLETED".equals(f.status())
                )
                .filter(f ->
                        team1.getName().equals(f.winner())
                )
                .count();

        int team2Wins = (int) fixtures.stream()
                .filter(f ->
                        "COMPLETED".equals(f.status())
                )
                .filter(f ->
                        team2.getName().equals(f.winner())
                )
                .count();

        int tiedMatches = (int) fixtures.stream()
                .filter(f ->
                        "COMPLETED".equals(f.status())
                )
                .filter(f ->
                        "Match tied".equalsIgnoreCase(
                                f.result()
                        )
                )
                .count();

        int remaining = Math.max(
                0,
                series.getTotalMatches() - completed
        );

        double completionPercentage =
                series.getTotalMatches() == 0
                        ? 0.0
                        : Math.round(
                        completed * 10000.0
                                / series.getTotalMatches()
                ) / 100.0;

        String leadingTeam = null;

        if (team1Wins > team2Wins) {

            leadingTeam = team1.getName();

        } else if (team2Wins > team1Wins) {

            leadingTeam = team2.getName();
        }

        String winner = null;

        if (team1Wins > team2Wins + remaining) {

            winner = team1.getName();

        } else if (
                team2Wins > team1Wins + remaining
        ) {

            winner = team2.getName();
        }

        String status;
        String result;

        if (remaining == 0) {

            status = "COMPLETED";

            result = winner == null
                    ? "Series drawn "
                    + team1Wins + "-" + team2Wins
                    : winner + " won the series "
                    + Math.max(team1Wins, team2Wins)
                    + "-"
                    + Math.min(team1Wins, team2Wins);

        } else if (completed > 0 || live > 0) {

            status = "LIVE";

            if (winner != null) {

                result = winner
                        + " has secured the series "
                        + Math.max(team1Wins, team2Wins)
                        + "-"
                        + Math.min(team1Wins, team2Wins);

            } else if (leadingTeam != null) {

                result = leadingTeam
                        + " leads the series "
                        + Math.max(team1Wins, team2Wins)
                        + "-"
                        + Math.min(team1Wins, team2Wins);

            } else {

                result = "Series level "
                        + team1Wins + "-" + team2Wins;
            }

        } else {

            status = "UPCOMING";
            result = "Series has not started";
        }

        MatchFixture liveMatch = fixtures.stream()
                .filter(f ->
                        "LIVE".equals(f.status())
                )
                .findFirst()
                .orElse(null);

        MatchFixture nextMatch = fixtures.stream()
                .filter(f ->
                        "UPCOMING".equals(f.status())
                )
                .findFirst()
                .orElse(null);

        SeriesBattingStats leadingRunScorer =
                batting.isEmpty()
                        ? null
                        : batting.get(0);

        SeriesBowlingStats leadingWicketTaker =
                bowling.isEmpty()
                        || bowling.get(0).totalWickets() == 0
                        ? null
                        : bowling.get(0);

        return new SeriesSummary(

                seriesId,
                series.getName(),
                series.getFormat(),

                team1.getId(),
                team1.getName(),
                team1.getShortName(),
                team1.getFlagCode(),

                team2.getId(),
                team2.getName(),
                team2.getShortName(),
                team2.getFlagCode(),

                series.getStartDate(),
                series.getEndDate(),

                series.getTotalMatches(),
                completed,
                live,
                upcoming,

                team1Wins,
                team2Wins,
                tiedMatches,

                completionPercentage,

                status,
                leadingTeam,
                winner,
                result,

                liveMatch,
                nextMatch,

                leadingRunScorer,
                leadingWicketTaker,

                standings,
                fixtures
        );
    }
}
