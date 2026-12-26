
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.MatchUpdate;
import com.krikbuzz.backend.dto.MatchNotificationEvent;

import com.krikbuzz.backend.entity.BallEvent;
import com.krikbuzz.backend.entity.Innings;
import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.entity.Player;

import com.krikbuzz.backend.repository.BallEventRepository;
import com.krikbuzz.backend.repository.InningsRepository;
import com.krikbuzz.backend.repository.MatchRepository;

import com.krikbuzz.backend.util.CricketRules;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class MatchSimulatorService {

    private static final Logger log =
            LoggerFactory.getLogger(
                    MatchSimulatorService.class
            );

    private final MatchRepository matchRepository;
    private final InningsRepository inningsRepository;
    private final BallEventRepository ballEventRepository;

    private final DeliveryOutcomeService deliveryOutcomeService;
    private final PlayerStatsService playerStatsService;
    private final BallCommentaryService ballCommentaryService;
    private final MatchLifecycleService matchLifecycleService;
    private final PredictionService predictionService;

    private final SeriesManagementService seriesManagementService;

    private final WinProbabilityService winProbabilityService;

    private final ApplicationEventPublisher eventPublisher;
    private final TransactionTemplate transactionTemplate;

    public MatchSimulatorService(
            MatchRepository matchRepository,
            InningsRepository inningsRepository,
            BallEventRepository ballEventRepository,
            DeliveryOutcomeService deliveryOutcomeService,
            PlayerStatsService playerStatsService,
            BallCommentaryService ballCommentaryService,
            MatchLifecycleService matchLifecycleService,
            PredictionService predictionService,
            SeriesManagementService seriesManagementService,
            WinProbabilityService winProbabilityService,
            ApplicationEventPublisher eventPublisher,
            PlatformTransactionManager transactionManager
    ) {

        this.matchRepository = matchRepository;
        this.inningsRepository = inningsRepository;
        this.ballEventRepository = ballEventRepository;

        this.deliveryOutcomeService = deliveryOutcomeService;
        this.playerStatsService = playerStatsService;
        this.ballCommentaryService = ballCommentaryService;
        this.matchLifecycleService = matchLifecycleService;
        this.predictionService = predictionService;

        this.seriesManagementService = seriesManagementService;

        this.winProbabilityService = winProbabilityService;

        this.eventPublisher = eventPublisher;

        this.transactionTemplate =
                new TransactionTemplate(transactionManager);
    }

    // ==========================================
    // MULTI-MATCH SIMULATOR
    // ==========================================

    @Scheduled(
            fixedRate = CricketRules.DELIVERY_INTERVAL_MS,
            initialDelay = 5000
    )
    public void simulateBall() {

        List<String> liveMatchIds =
                matchRepository
                        .findByStatus(CricketRules.LIVE)
                        .stream()
                        .map(Match::getId)
                        .toList();

        for (String matchId : liveMatchIds) {

            try {

                transactionTemplate.executeWithoutResult(
                        transactionStatus ->
                                simulateMatchDelivery(matchId)
                );

            } catch (Exception exception) {

                log.error(
                        "Failed to simulate delivery for match {}",
                        matchId,
                        exception
                );
            }
        }
    }

    // ==========================================
    // SIMULATE ONE DELIVERY
    // ==========================================

    private void simulateMatchDelivery(
            String matchId
    ) {

        Match match = matchRepository
                .findByIdForUpdate(matchId)
                .orElse(null);

        if (match == null
                || !CricketRules.LIVE.equals(
                match.getStatus()
        )) {

            return;
        }

        Innings innings = inningsRepository
                .findByMatch_IdAndInningsNumber(
                        matchId,
                        match.getCurrentInnings()
                )
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Active innings not found"
                        )
                );

        if (!CricketRules.LIVE.equals(
                innings.getStatus()
        )) {

            return;
        }

        // Safety check
        if (matchLifecycleService
                .isInningsFinished(innings)) {

            matchLifecycleService.finishInnings(
                    match,
                    innings
            );

            updateSeriesIfPresent(match);

            return;
        }

        // Generate delivery outcome
        int outcome =
                deliveryOutcomeService
                        .generateOutcome(innings);

        boolean wicket =
                outcome == CricketRules.WICKET;

        int runs = wicket ? 0 : outcome;

        int deliveryNumber =
                match.getTotalDeliveries() + 1;

        int inningsBallNumber =
                innings.getBalls() + 1;

        // Create delivery record
        BallEvent ballEvent = new BallEvent();

        ballEvent.setMatchId(matchId);
        ballEvent.setInnings(innings);

        ballEvent.setBallNumber(deliveryNumber);

        ballEvent.setInningsNumber(
                innings.getInningsNumber()
        );

        ballEvent.setInningsBallNumber(
                inningsBallNumber
        );

        ballEvent.setRuns(runs);
        ballEvent.setWicket(wicket);

        ballEvent.setTarget(
                innings.getTarget()
        );

        ballEvent.setTimestamp(
                Instant.now()
                        .truncatedTo(ChronoUnit.MICROS)
        );

        // Update individual player statistics
        playerStatsService.updateAfterDelivery(
                innings,
                ballEvent
        );

        ballEvent.setTotalRuns(
                innings.getRuns()
        );

        ballEvent.setTotalWickets(
                innings.getWickets()
        );

        // Generate normal commentary
        ballEvent.setCommentary(
                ballCommentaryService
                        .generateCommentary(ballEvent)
        );

        // Update match score
        match.setTotalDeliveries(
                deliveryNumber
        );

        matchLifecycleService
                .synchronizeMatchScore(
                        match,
                        innings
                );

        inningsRepository.save(innings);
        ballEventRepository.save(ballEvent);

        // Evaluate predictions
        predictionService.evaluatePredictions(
                matchId,
                deliveryNumber,
                runs,
                wicket
        );

        // Check whether innings has finished
        boolean inningsCompleted =
                matchLifecycleService
                        .isInningsFinished(innings);

        if (inningsCompleted) {

            matchLifecycleService.finishInnings(
                    match,
                    innings
            );
        }

        boolean matchCompleted =
                CricketRules.COMPLETED.equals(
                        match.getStatus()
                );

        // ======================================
        // PHASE 7: CALCULATE WIN PROBABILITY
        // ======================================

        WinProbabilityService.WinProbability probability =
                winProbabilityService.calculate(match);

        ballEvent.setTeam1WinProbability(
                probability.team1WinProbability()
        );

        ballEvent.setTeam2WinProbability(
                probability.team2WinProbability()
        );

        // Persist probabilities with delivery record
        ballEventRepository.save(ballEvent);

        matchRepository.save(match);

        // Update series after match completion
        if (matchCompleted) {

            updateSeriesIfPresent(match);

            log.info(
                    "Match {} completed: {}",
                    matchId,
                    match.getResult()
            );
        }

        // Retrieve active innings for next delivery
        Innings activeInnings = null;

        if (!matchCompleted) {

            activeInnings = inningsRepository
                    .findByMatch_IdAndInningsNumber(
                            matchId,
                            match.getCurrentInnings()
                    )
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Active innings not found"
                            )
                    );
        }

        // Prepare WebSocket match update
        MatchUpdate update = createMatchUpdate(
                match,
                innings,
                activeInnings,
                ballEvent,
                outcome,
                inningsCompleted,
                matchCompleted
        );

        // Publish events for transactional listeners
        eventPublisher.publishEvent(update);

        publishNotificationEvents(update);
    }

    // ==========================================
    // CREATE MATCH UPDATE DTO
    // ==========================================

    private MatchUpdate createMatchUpdate(
            Match match,
            Innings deliveryInnings,
            Innings activeInnings,
            BallEvent ballEvent,
            int outcome,
            boolean inningsCompleted,
            boolean matchCompleted
    ) {

        Player striker = activeInnings == null
                ? null
                : activeInnings.getStriker();

        Player nonStriker = activeInnings == null
                ? null
                : activeInnings.getNonStriker();

        Player currentBowler = activeInnings == null
                ? null
                : activeInnings.getCurrentBowler();

        return new MatchUpdate(

                match.getId(),

                match.getBattingTeam(),
                match.getRuns(),
                match.getWickets(),
                match.getBalls(),
                match.getTotalOvers(),
                match.getStatus(),

                ballEvent.getBallNumber(),
                ballEvent.getRuns(),
                ballEvent.isWicket(),
                ballEvent.getCommentary(),
                ballEvent.getTimestamp(),

                match.getTeam1(),
                match.getTeam2(),

                match.getCurrentInnings(),
                match.getTotalDeliveries(),
                match.getTarget(),

                match.getOvers(),
                match.getCurrentRunRate(),
                match.getRequiredRunRate(),
                match.getRunsRequired(),
                match.getBallsRemaining(),

                getPlayerId(striker),
                getPlayerName(striker),

                getPlayerId(nonStriker),
                getPlayerName(nonStriker),

                getPlayerId(currentBowler),
                getPlayerName(currentBowler),

                getPlayerId(ballEvent.getBatter()),
                getPlayerName(ballEvent.getBatter()),

                getPlayerId(ballEvent.getBowler()),
                getPlayerName(ballEvent.getBowler()),

                getPlayerId(ballEvent.getDismissedPlayer()),
                getPlayerName(ballEvent.getDismissedPlayer()),

                ballEvent.getDismissalType(),

                ballEvent.getInningsNumber(),
                ballEvent.getInningsBallNumber(),
                ballEvent.getOverNumber(),

                deliveryInnings
                        .getBattingTeam()
                        .getName(),

                ballEvent.getTotalRuns(),
                ballEvent.getTotalWickets(),

                deliveryOutcomeService
                        .getOutcomeName(outcome),

                match.getWinner(),
                match.getResult(),
                match.getWinningMargin(),

                inningsCompleted,
                matchCompleted
        );
    }

    // ==========================================
    // SERIES STATUS UPDATE
    // ==========================================

    private void updateSeriesIfPresent(
            Match match
    ) {

        if (match.getSeries() != null) {

            seriesManagementService.updateSeriesStatus(
                    match.getSeries().getId()
            );
        }
    }

    // ==========================================
    // NOTIFICATION EVENTS
    // ==========================================

    private void publishNotificationEvents(
            MatchUpdate update
    ) {

        if (update.wicket()) {

            eventPublisher.publishEvent(
                    MatchNotificationEvent
                            .fromWicket(update)
            );
        }

        if (update.ballRuns() == 6
                && !update.wicket()) {

            eventPublisher.publishEvent(
                    MatchNotificationEvent
                            .fromSix(update)
            );
        }

        if (update.matchCompleted()) {

            eventPublisher.publishEvent(
                    MatchNotificationEvent
                            .fromMatchResult(update)
            );
        }
    }

    // ==========================================
    // PLAYER HELPER METHODS
    // ==========================================

    private String getPlayerId(Player player) {

        return player == null
                ? null
                : player.getId();
    }

    private String getPlayerName(Player player) {

        return player == null
                ? null
                : player.getName();
    }
}
