
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.MatchUpdate;
import com.krikbuzz.backend.dto.MatchAnalysisContext;
import com.krikbuzz.backend.dto.MatchAnalysisResponse;

import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.BallEventRepository;

import com.krikbuzz.backend.entity.BallEvent;

import org.springframework.beans.factory.annotation.Qualifier;

import org.springframework.messaging.simp.SimpMessagingTemplate;

import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import org.springframework.stereotype.Service;

import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MatchAnalysisAutomationService {

    private static final Logger log =
            LoggerFactory.getLogger(
                    MatchAnalysisAutomationService.class
            );

    private static final int MOMENTUM_COOLDOWN_BALLS = 18;

    private static final double MOMENTUM_THRESHOLD = 15.0;

    private final MatchAnalysisContextService contextService;
    private final MatchAnalysisService analysisService;
    private final PlayerOfMatchService playerOfMatchService;
    private final SeriesAnalysisService seriesAnalysisService;

    private final MatchRepository matchRepository;
    private final BallEventRepository ballEventRepository;

    private final SimpMessagingTemplate messagingTemplate;

    private final ThreadPoolTaskExecutor analysisExecutor;

    private final Map<String, Double> probabilityBaselines =
            new ConcurrentHashMap<>();

    private final Map<String, Integer> lastMomentumBall =
            new ConcurrentHashMap<>();

    public MatchAnalysisAutomationService(

            MatchAnalysisContextService contextService,

            MatchAnalysisService analysisService,

            PlayerOfMatchService playerOfMatchService,

            SeriesAnalysisService seriesAnalysisService,

            MatchRepository matchRepository,

            BallEventRepository ballEventRepository,

            SimpMessagingTemplate messagingTemplate,

            @Qualifier("analysisTaskExecutor")
            ThreadPoolTaskExecutor analysisExecutor
    ) {

        this.contextService = contextService;
        this.analysisService = analysisService;
        this.playerOfMatchService = playerOfMatchService;
        this.seriesAnalysisService = seriesAnalysisService;

        this.matchRepository = matchRepository;
        this.ballEventRepository = ballEventRepository;

        this.messagingTemplate = messagingTemplate;

        this.analysisExecutor = analysisExecutor;
    }

    // ==========================================
    // LISTEN TO COMMITTED MATCH UPDATES
    // ==========================================

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleMatchUpdate(MatchUpdate update) {

        try {

            String analysisType =
                    determineAnalysisType(update);

            if (analysisType == null) {
                return;
            }

            // Capture the match situation before
            // sending the AI work to the background.

            MatchAnalysisContext context =
                    contextService.buildContext(
                            update.matchId(),
                            analysisType
                    );

            analysisExecutor.execute(
                    () -> processAnalysis(update, context)
            );

        } catch (Exception exception) {

            log.warn(
                    "Could not schedule match analysis "
                            + "for {}: {}",
                    update.matchId(),
                    exception.getMessage()
            );
        }
    }

    // ==========================================
    // DETECT IMPORTANT MATCH STAGES
    // ==========================================

    private String determineAnalysisType(
            MatchUpdate update
    ) {

        if (update.matchCompleted()) {

            probabilityBaselines.remove(
                    update.matchId()
            );

            lastMomentumBall.remove(
                    update.matchId()
            );

            return "MATCH_SUMMARY";
        }

        if (update.inningsCompleted()) {

            probabilityBaselines.remove(
                    update.matchId()
            );

            return "INNINGS_SUMMARY";
        }

        int inningsBall = update.inningsBallNumber();

        if (inningsBall == 36) {

            return "POWERPLAY_ANALYSIS";
        }

        if (inningsBall == 60) {

            return "MID_INNINGS_ANALYSIS";
        }

        if (inningsBall == 96) {

            return "DEATH_OVERS_ANALYSIS";
        }

        // Check momentum only at the end of an over.

        if (inningsBall > 0
                && inningsBall % 6 == 0) {

            if (hasMomentumShift(update)) {

                return "MOMENTUM_SHIFT";
            }
        }

        return null;
    }

    // ==========================================
    // DETECT WIN PROBABILITY CHANGES
    // ==========================================

    private boolean hasMomentumShift(
            MatchUpdate update
    ) {

        BallEvent latestBall =
                ballEventRepository
                        .findByMatchIdAndBallNumber(
                                update.matchId(),
                                update.ballNumber()
                        )
                        .orElse(null);

        if (latestBall == null
                || latestBall.getTeam1WinProbability() == null) {

            return false;
        }

        double currentProbability =
                latestBall.getTeam1WinProbability();

        Double baseline =
                probabilityBaselines.putIfAbsent(
                        update.matchId(),
                        currentProbability
                );

        if (baseline == null) {
            return false;
        }

        int previousAnalysisBall =
                lastMomentumBall.getOrDefault(
                        update.matchId(),
                        0
                );

        double change =
                Math.abs(currentProbability - baseline);

        boolean cooldownCompleted =
                update.ballNumber()
                        - previousAnalysisBall
                        >= MOMENTUM_COOLDOWN_BALLS;

        if (change >= MOMENTUM_THRESHOLD
                && cooldownCompleted) {

            probabilityBaselines.put(
                    update.matchId(),
                    currentProbability
            );

            lastMomentumBall.put(
                    update.matchId(),
                    update.ballNumber()
            );

            return true;
        }

        return false;
    }

    // ==========================================
    // BACKGROUND ANALYSIS PROCESSING
    // ==========================================

    private void processAnalysis(
            MatchUpdate update,
            MatchAnalysisContext context
    ) {

        try {

            MatchAnalysisContext finalContext = context;

            if (update.matchCompleted()) {

                // Select Player of the Match first.

                playerOfMatchService.selectPlayerOfMatch(
                        update.matchId()
                );

                // Refresh context to include the award.

                finalContext =
                        contextService.buildContext(
                                update.matchId(),
                                "MATCH_SUMMARY"
                        );
            }

            MatchAnalysisResponse response =
                    analysisService.generateFromContext(
                            finalContext
                    );

            messagingTemplate.convertAndSend(

                    "/topic/analysis/" + update.matchId(),

                    (Object) response
            );

            log.info(
                    "Analysis generated: {} | Match: {}",
                    response.analysisType(),
                    update.matchId()
            );

        } catch (Exception exception) {

            log.warn(
                    "Match analysis failed for {}: {}",
                    update.matchId(),
                    exception.getMessage()
            );
        }

        // Series analysis is attempted independently.

        if (update.matchCompleted()) {

            try {

                String seriesId =
                        matchRepository
                                .findById(update.matchId())

                                .filter(match ->
                                        match.getSeries() != null
                                )

                                .map(match ->
                                        match.getSeries().getId()
                                )

                                .orElse(null);

                if (seriesId != null) {

                    var seriesAnalysis =
                            seriesAnalysisService
                                    .generateAnalysis(seriesId);

                    messagingTemplate.convertAndSend(

                            "/topic/series-analysis/"
                                    + seriesId,

                            (Object) seriesAnalysis
                    );
                }

            } catch (Exception exception) {

                log.warn(
                        "Series analysis failed: {}",
                        exception.getMessage()
                );
            }
        }
    }
}
