
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.SeriesAnalysisResponse;
import com.krikbuzz.backend.dto.SeriesBattingStats;
import com.krikbuzz.backend.dto.SeriesBowlingStats;

import com.krikbuzz.backend.entity.Series;
import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.entity.SeriesAnalysis;

import com.krikbuzz.backend.repository.SeriesRepository;
import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.SeriesAnalysisRepository;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SeriesAnalysisService {

    private final SeriesRepository seriesRepository;
    private final MatchRepository matchRepository;
    private final SeriesAnalysisRepository analysisRepository;
    private final SeriesStatisticsService statisticsService;
    private final GeminiService geminiService;

    public SeriesAnalysisService(
            SeriesRepository seriesRepository,
            MatchRepository matchRepository,
            SeriesAnalysisRepository analysisRepository,
            SeriesStatisticsService statisticsService,
            GeminiService geminiService
    ) {

        this.seriesRepository = seriesRepository;
        this.matchRepository = matchRepository;
        this.analysisRepository = analysisRepository;
        this.statisticsService = statisticsService;
        this.geminiService = geminiService;
    }

    // ==========================================
    // GENERATE SERIES ANALYSIS
    // ==========================================

    public synchronized SeriesAnalysisResponse generateAnalysis(
            String seriesId
    ) {

        Series series = seriesRepository.findById(seriesId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Series not found: " + seriesId
                        )
                );

        List<Match> matches =
                matchRepository
                        .findBySeries_IdOrderByMatchNumberAsc(
                                seriesId
                        );

        List<Match> completedMatches =
                matches.stream()

                        .filter(match ->
                                "COMPLETED".equals(
                                        match.getStatus()
                                )
                        )

                        .toList();

        int completedCount = completedMatches.size();

        if (completedCount == 0) {

            throw new IllegalStateException(
                    "No matches have been completed."
            );
        }

        boolean liveMatchExists =
                matches.stream().anyMatch(match ->
                        "LIVE".equals(match.getStatus())
                );

        // Avoid including live-match statistics in a
        // completed-match series analysis.

        if (liveMatchExists) {

            throw new IllegalStateException(
                    "Series analysis will be updated "
                            + "after the live match finishes."
            );
        }

        // Reuse previously generated analysis

        Optional<SeriesAnalysis> existing =
                analysisRepository
                        .findBySeriesIdAndCompletedMatches(
                                seriesId,
                                completedCount
                        );

        if (existing.isPresent()) {

            return toResponse(existing.get());
        }

        String team1 = series.getTeam1().getName();
        String team2 = series.getTeam2().getName();

        long team1Wins = completedMatches.stream()

                .filter(match ->
                        team1.equals(match.getWinner())
                )

                .count();

        long team2Wins = completedMatches.stream()

                .filter(match ->
                        team2.equals(match.getWinner())
                )

                .count();

        long tiedMatches =
                completedCount - team1Wins - team2Wins;

        String leadingTeam =
                team1Wins > team2Wins
                        ? team1
                        : team2Wins > team1Wins
                        ? team2
                        : "LEVEL";

        String winner =
                series.getWinner() != null
                        ? series.getWinner().getName()
                        : null;

        // Leading batting performance

        List<SeriesBattingStats> battingStats =
                statisticsService
                        .getSeriesBattingStats(seriesId);

        SeriesBattingStats leadingBatter =
                battingStats.isEmpty()
                        ? null
                        : battingStats.get(0);

        // Leading bowling performance

        List<SeriesBowlingStats> bowlingStats =
                statisticsService
                        .getSeriesBowlingStats(seriesId);

        SeriesBowlingStats leadingBowler =
                bowlingStats.isEmpty()
                        ? null
                        : bowlingStats.get(0);

        String leadingRunScorer =
                leadingBatter != null
                        ? leadingBatter.playerName()
                        : null;

        int leadingRuns =
                leadingBatter != null
                        ? leadingBatter.totalRuns()
                        : 0;

        String leadingWicketTaker =
                leadingBowler != null
                        ? leadingBowler.playerName()
                        : null;

        int leadingWickets =
                leadingBowler != null
                        ? leadingBowler.totalWickets()
                        : 0;

        String matchResults =
                completedMatches.stream()

                        .map(match ->
                                "Match "
                                        + match.getMatchNumber()
                                        + ": "
                                        + match.getResult()
                        )

                        .collect(Collectors.joining("; "));

        boolean seriesCompleted =
                "COMPLETED".equals(series.getStatus());

        String title =
                seriesCompleted
                        ? "Final Series Analysis"
                        : "Series Analysis - After Match "
                        + completedCount;

        // ======================================
        // BUILD AI PROMPT
        // ======================================

        String prompt = """
                You are a professional cricket analyst
                for Krikbuzz Live.

                Analyse this simulated T20 cricket series.
                Do not describe it as a real-world event.

                Series: %s
                Series status: %s

                Teams: %s vs %s

                Completed matches: %d
                Total matches: %d

                %s wins: %d
                %s wins: %d

                Tied matches: %d

                Leading team: %s
                Declared series winner: %s
                Series result: %s

                Leading run scorer: %s
                Total runs: %d

                Leading wicket taker: %s
                Total wickets: %d

                Completed match results: %s

                Write a professional analysis of no more
                than 150 words.

                Explain the series standings, key player
                contributions and performance trends.

                If the series is ongoing, explain what
                the teams need to improve in future matches.

                If the series is completed, summarize
                the overall result.

                Distinguish a current series leader,
                an already-clinched winner and a completed
                series.

                Do not invent scores, players, records,
                injuries or future match outcomes.

                Return plain text.
                """.formatted(

                series.getName(),
                series.getStatus(),

                team1,
                team2,

                completedCount,
                series.getTotalMatches(),

                team1,
                team1Wins,

                team2,
                team2Wins,

                tiedMatches,

                leadingTeam,
                winner,
                series.getResult(),

                leadingRunScorer,
                leadingRuns,

                leadingWicketTaker,
                leadingWickets,

                matchResults
        );

        Optional<String> aiResponse =
                geminiService.generateText(prompt)

                        .map(String::strip)

                        .filter(text ->
                                !text.isBlank()
                                        && text.length() <= 4000
                        );

        // ======================================
        // FALLBACK ANALYSIS
        // ======================================

        String fallback =
                completedCount + " of "
                        + series.getTotalMatches()
                        + " matches have been completed. "

                        + team1 + " have won "
                        + team1Wins + " match(es), while "

                        + team2 + " have won "
                        + team2Wins + " match(es). "

                        + tiedMatches
                        + " match(es) ended in a tie. ";

        if ("LEVEL".equals(leadingTeam)) {

            fallback += "The series standings are level. ";

        } else {

            fallback += leadingTeam
                    + " are leading the series. ";
        }

        if (winner != null) {

            fallback += winner
                    + " have secured the series. ";
        }

        if (seriesCompleted && series.getResult() != null) {

            fallback += series.getResult() + ". ";
        }

        if (leadingRunScorer != null) {

            fallback += leadingRunScorer
                    + " leads the batting rankings with "
                    + leadingRuns + " runs. ";
        }

        if (leadingWicketTaker != null) {

            fallback += leadingWicketTaker
                    + " leads the bowling rankings with "
                    + leadingWickets + " wickets.";
        }

        // ======================================
        // SAVE ANALYSIS
        // ======================================

        SeriesAnalysis record = new SeriesAnalysis();

        record.setSeriesId(seriesId);
        record.setSeriesName(series.getName());
        record.setTitle(title);

        record.setAnalysis(
                aiResponse.orElse(fallback)
        );

        record.setSource(
                aiResponse.isPresent()
                        ? "GEMINI_AI"
                        : "MATCH_DATA"
        );

        record.setCompletedMatches(completedCount);

        record.setTotalMatches(
                series.getTotalMatches()
        );

        record.setLeadingTeam(leadingTeam);
        record.setWinner(winner);

        record.setLeadingRunScorer(
                leadingRunScorer
        );

        record.setLeadingRuns(leadingRuns);

        record.setLeadingWicketTaker(
                leadingWicketTaker
        );

        record.setLeadingWickets(leadingWickets);

        record.setCreatedAt(Instant.now());

        SeriesAnalysis saved =
                analysisRepository.save(record);

        return toResponse(saved);
    }

    // ==========================================
    // RETRIEVE LATEST SERIES ANALYSIS
    // ==========================================

    public Optional<SeriesAnalysisResponse>
    getLatestAnalysis(String seriesId) {

        return analysisRepository
                .findFirstBySeriesIdOrderByCompletedMatchesDesc(
                        seriesId
                )

                .map(this::toResponse);
    }

    // ==========================================
    // RETRIEVE SERIES ANALYSIS HISTORY
    // ==========================================

    public List<SeriesAnalysisResponse>
    getAnalysisHistory(String seriesId) {

        return analysisRepository
                .findBySeriesIdOrderByCompletedMatchesDesc(
                        seriesId
                )

                .stream()

                .map(this::toResponse)

                .toList();
    }

    // ==========================================
    // CONVERT ENTITY TO DTO
    // ==========================================

    private SeriesAnalysisResponse toResponse(
            SeriesAnalysis record
    ) {

        return new SeriesAnalysisResponse(

                record.getId(),

                record.getSeriesId(),

                record.getSeriesName(),

                record.getTitle(),

                record.getAnalysis(),

                record.getSource(),

                record.getCompletedMatches(),

                record.getTotalMatches(),

                record.getLeadingTeam(),

                record.getWinner(),

                record.getLeadingRunScorer(),

                record.getLeadingRuns(),

                record.getLeadingWicketTaker(),

                record.getLeadingWickets(),

                record.getCreatedAt()
        );
    }
}
