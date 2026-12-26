
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.MatchAnalysisContext;
import com.krikbuzz.backend.dto.MatchAnalysisResponse;

import com.krikbuzz.backend.entity.MatchAnalysis;

import com.krikbuzz.backend.repository.MatchAnalysisRepository;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
public class MatchAnalysisService {

    private static final Set<String> ALLOWED_TYPES =
            Set.of(
                    "POWERPLAY_ANALYSIS",
                    "MID_INNINGS_ANALYSIS",
                    "DEATH_OVERS_ANALYSIS",
                    "MOMENTUM_SHIFT",
                    "INNINGS_SUMMARY",
                    "MATCH_SUMMARY"
            );

    private final MatchAnalysisRepository analysisRepository;
    private final MatchAnalysisContextService contextService;
    private final GeminiService geminiService;

    public MatchAnalysisService(
            MatchAnalysisRepository analysisRepository,
            MatchAnalysisContextService contextService,
            GeminiService geminiService
    ) {

        this.analysisRepository = analysisRepository;
        this.contextService = contextService;
        this.geminiService = geminiService;
    }

    // ==========================================
    // GENERATE AND SAVE MATCH ANALYSIS
    // ==========================================

    public synchronized MatchAnalysisResponse generateAnalysis(
            String matchId,
            String analysisType
    ) {

        if (!ALLOWED_TYPES.contains(analysisType)) {

            throw new IllegalArgumentException(
                    "Invalid analysis type."
            );
        }

        MatchAnalysisContext context =
                contextService.buildContext(
                        matchId,
                        analysisType
                );

        return generateFromContext(context);
    }

    public synchronized MatchAnalysisResponse generateFromContext(
            MatchAnalysisContext context
    ) {

        if (!ALLOWED_TYPES.contains(
                context.analysisType()
        )) {

            throw new IllegalArgumentException(
                    "Invalid analysis type."
            );
        }

        Optional<MatchAnalysis> existing =
                analysisRepository
                        .findByMatchIdAndAnalysisTypeOrderByBallNumberDesc(
                                context.matchId(),
                                context.analysisType()
                        )

                        .stream()

                        .filter(record ->
                                record.getBallNumber()
                                        == context.ballNumber()
                        )

                        .findFirst();

        if (existing.isPresent()) {

            return toResponse(existing.get());
        }

        String prompt = buildPrompt(context);

        Optional<String> aiResponse =
                geminiService.generateText(prompt)

                        .map(String::strip)

                        .filter(text ->
                                !text.isBlank()
                                        && text.length() <= 4000
                        );

        String analysis =
                aiResponse.orElseGet(
                        () -> generateFallback(context)
                );

        MatchAnalysis record = new MatchAnalysis();

        record.setMatchId(context.matchId());
        record.setAnalysisType(context.analysisType());
        record.setTitle(context.title());

        record.setAnalysis(analysis);

        record.setSource(
                aiResponse.isPresent()
                        ? "GEMINI_AI"
                        : "MATCH_DATA"
        );

        record.setInningsNumber(context.inningsNumber());
        record.setBallNumber(context.ballNumber());

        record.setBattingTeam(context.battingTeam());
        record.setRuns(context.runs());
        record.setWickets(context.wickets());
        record.setOvers(context.overs());

        record.setTarget(context.target());

        record.setCurrentRunRate(
                context.currentRunRate()
        );

        record.setRequiredRunRate(
                context.requiredRunRate()
        );

        record.setTeam1WinProbability(
                context.team1WinProbability()
        );

        record.setTeam2WinProbability(
                context.team2WinProbability()
        );

        record.setFeaturedPlayerId(
                context.featuredPlayerId()
        );

        record.setFeaturedPlayerName(
                context.featuredPlayerName()
        );

        record.setCreatedAt(Instant.now());

        MatchAnalysis saved =
                analysisRepository.save(record);

        return toResponse(saved);
    }

    // ==========================================
    // BUILD GEMINI PROMPT
    // ==========================================

    private String buildPrompt(
            MatchAnalysisContext context
    ) {

        return """
                You are a professional cricket analyst
                for Krikbuzz Live.

                This is a simulated T20 cricket match,
                not a real-world live cricket match.

                Generate a concise analysis of no more
                than 120 words.

                Analysis type: %s

                Teams: %s vs %s
                Match status: %s
                Current innings: %d
                Batting team: %s

                Current score: %d/%d
                Overs: %s
                Target: %d
                Runs required: %d
                Balls remaining: %d

                Current run rate: %.2f
                Required run rate: %.2f

                %s win probability: %.2f percent
                %s win probability: %.2f percent

                Scorecard: %s

                Top batting performances: %s
                Top bowling performances: %s

                Recent deliveries: %s

                Featured player: %s
                Winner: %s
                Match result: %s

                Instructions:

                Explain the match situation, important
                performances and momentum.

                For an ongoing match, include a relevant
                tactical recommendation.

                For a completed match, explain the result
                and important contributions instead of
                recommending future tactics.

                Win probabilities are heuristic estimates,
                not calibrated predictions or guarantees.

                Use only the supplied match information.
                Do not invent players, scores, fielding
                events, injuries, records or shot details.

                Do not invent a previous win probability
                or claim a measured change unless supplied.

                A target of zero means no chase target
                has been established.

                For an innings summary, prioritize the
                completed innings in the scorecard, even
                if the next innings has already started.

                Return readable plain text.
                """.formatted(

                context.analysisType(),

                context.team1(),
                context.team2(),
                context.matchStatus(),
                context.inningsNumber(),
                context.battingTeam(),

                context.runs(),
                context.wickets(),
                context.overs(),
                context.target(),
                context.runsRequired(),
                context.ballsRemaining(),

                context.currentRunRate(),
                context.requiredRunRate(),

                context.team1(),
                context.team1WinProbability(),

                context.team2(),
                context.team2WinProbability(),

                context.scorecardSummary(),

                context.battingPerformances(),
                context.bowlingPerformances(),
                context.recentDeliveries(),

                context.featuredPlayerName(),
                context.winner(),
                context.result()
        );
    }

    // ==========================================
    // STATISTICS-BASED FALLBACK ANALYSIS
    // ==========================================

    private String generateFallback(
            MatchAnalysisContext context
    ) {

        StringBuilder analysis =
                new StringBuilder();

        if ("COMPLETED".equals(
                context.matchStatus()
        )) {

            analysis.append(
                    context.result() != null
                            ? context.result()
                            : "The match has been completed."
            );

            analysis.append(" Final scorecard: ")
                    .append(context.scorecardSummary())
                    .append(". ");

        } else if ("INNINGS_SUMMARY".equals(
                context.analysisType()
        )) {

            analysis.append("Innings update: ")
                    .append(context.scorecardSummary())
                    .append(". ");

            if (context.target() > 0) {

                analysis.append("The chase target is ")
                        .append(context.target())
                        .append(" runs. ");
            }

        } else {

            analysis.append(context.battingTeam())
                    .append(" are ")
                    .append(context.runs())
                    .append("/")
                    .append(context.wickets())
                    .append(" after ")
                    .append(context.overs())
                    .append(" overs. ");

            analysis.append("Current run rate: ")
                    .append(format(
                            context.currentRunRate()
                    ))
                    .append(". ");

            if (context.inningsNumber() == 2) {

                analysis.append("The batting team needs ")
                        .append(context.runsRequired())
                        .append(" runs from ")
                        .append(context.ballsRemaining())
                        .append(" balls. ");

                analysis.append("Required run rate: ")
                        .append(format(
                                context.requiredRunRate()
                        ))
                        .append(". ");
            }

            analysis.append("Estimated win probability: ")
                    .append(context.team1())
                    .append(" ")
                    .append(format(
                            context.team1WinProbability()
                    ))
                    .append("%, ")
                    .append(context.team2())
                    .append(" ")
                    .append(format(
                            context.team2WinProbability()
                    ))
                    .append("%. ");
        }

        if (!context.battingPerformances().isBlank()) {

            analysis.append("Leading batting performances: ")
                    .append(context.battingPerformances())
                    .append(". ");
        }

        if (!context.bowlingPerformances().isBlank()) {

            analysis.append("Leading bowling performances: ")
                    .append(context.bowlingPerformances())
                    .append(". ");
        }

        if ("COMPLETED".equals(context.matchStatus())
                && context.featuredPlayerName() != null) {

            analysis.append("Featured player: ")
                    .append(context.featuredPlayerName())
                    .append(". ");
        }

        return analysis.toString().strip();
    }

    private String format(double value) {

        return String.format(
                Locale.ROOT,
                "%.2f",
                value
        );
    }

    // ==========================================
    // RETRIEVE STORED ANALYSIS
    // ==========================================

    public List<MatchAnalysisResponse> getMatchAnalysis(
            String matchId
    ) {

        return analysisRepository
                .findByMatchIdOrderByBallNumberDescCreatedAtDesc(
                        matchId
                )

                .stream()

                .map(this::toResponse)

                .toList();
    }

    public Optional<MatchAnalysisResponse> getLatestAnalysis(
            String matchId
    ) {

        return analysisRepository
                .findFirstByMatchIdOrderByBallNumberDescCreatedAtDesc(
                        matchId
                )

                .map(this::toResponse);
    }

    public List<MatchAnalysisResponse> getAnalysisByType(
            String matchId,
            String analysisType
    ) {

        return analysisRepository
                .findByMatchIdAndAnalysisTypeOrderByBallNumberDesc(
                        matchId,
                        analysisType
                )

                .stream()

                .map(this::toResponse)

                .toList();
    }

    // ==========================================
    // CONVERT ENTITY TO DTO
    // ==========================================

    private MatchAnalysisResponse toResponse(
            MatchAnalysis record
    ) {

        return new MatchAnalysisResponse(

                record.getId(),

                record.getMatchId(),

                record.getAnalysisType(),

                record.getTitle(),

                record.getAnalysis(),

                record.getSource(),

                record.getInningsNumber(),

                record.getBallNumber(),

                record.getBattingTeam(),

                record.getRuns(),

                record.getWickets(),

                record.getOvers(),

                record.getTarget(),

                record.getCurrentRunRate(),

                record.getRequiredRunRate(),

                record.getTeam1WinProbability(),

                record.getTeam2WinProbability(),

                record.getFeaturedPlayerId(),

                record.getFeaturedPlayerName(),

                record.getCreatedAt()
        );
    }
}
