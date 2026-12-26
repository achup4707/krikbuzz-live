package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.MatchUpdate;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AiCommentaryService {

    private final GeminiService geminiService;

    private final AiCommentaryPersistenceService
            persistenceService;

    private final SimpMessagingTemplate messagingTemplate;

    public AiCommentaryService(
            GeminiService geminiService,
            AiCommentaryPersistenceService persistenceService,
            SimpMessagingTemplate messagingTemplate) {

        this.geminiService = geminiService;
        this.persistenceService = persistenceService;
        this.messagingTemplate = messagingTemplate;
    }

    @Async("aiTaskExecutor")
    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void generateCommentary(MatchUpdate update) {

        // Generate AI commentary only for important events
        if (!isImportantDelivery(update)) {
            return;
        }

        try {

            String prompt = buildPrompt(update);

            Optional<String> response =
                    geminiService.generateText(prompt);

            if (response.isEmpty()) {
                return;
            }

            String commentary = response.get().strip();

            if (commentary.isBlank()
                    || commentary.length() > 1000) {

                return;
            }

            // Save AI commentary in PostgreSQL
            boolean saved =
                    persistenceService.saveCommentary(
                            update,
                            commentary
                    );

            if (!saved) {
                return;
            }

            // Prepare WebSocket message
            Map<String, Object> payload = new HashMap<>();

            payload.put("matchId", update.matchId());
            payload.put("ballNumber", update.ballNumber());

            payload.put(
                    "inningsNumber",
                    update.inningsNumber()
            );

            payload.put(
                    "inningsBallNumber",
                    update.inningsBallNumber()
            );

            payload.put(
                    "overNumber",
                    update.overNumber()
            );

            payload.put(
                    "batterName",
                    update.batterName()
            );

            payload.put(
                    "bowlerName",
                    update.bowlerName()
            );

            payload.put("commentary", commentary);
            payload.put("source", "AI");
            payload.put("timestamp", update.timestamp());

            // Broadcast AI commentary
            messagingTemplate.convertAndSend(
                    "/topic/commentary/" + update.matchId(),
                    (Object) payload
            );

        } catch (Exception exception) {

            // AI failure must not interrupt the match
            System.err.println(
                    "AI commentary failed for match "
                            + update.matchId()
                            + ", ball "
                            + update.ballNumber()
                            + ": "
                            + exception.getClass()
                            .getSimpleName()
            );
        }
    }

    private boolean isImportantDelivery(
            MatchUpdate update) {

        return update.wicket()
                || update.ballRuns() == 4
                || update.ballRuns() == 6
                || update.inningsCompleted()
                || update.matchCompleted();
    }

    private String buildPrompt(MatchUpdate update) {

        return """
                You are a professional cricket commentator
                working for Krikbuzz Live.

                This is a simulated T20 cricket match,
                not a real-world live match.

                Generate one short, exciting and accurate
                cricket commentary of no more than 30 words.

                Match: %s vs %s

                Latest delivery information:

                Innings: %d
                Batting team: %s
                Over: %s
                Batter: %s
                Bowler: %s
                Outcome: %s
                Runs scored: %d
                Wicket: %s
                Dismissed player: %s
                Dismissal type: %s
                Score after delivery: %d/%d
                Normal commentary: %s

                Innings completed: %s
                Match completed: %s
                Match result: %s

                Current match state:

                Active innings: %d
                Current batting team: %s
                Current score: %d/%d
                Target: %d
                Runs required: %d
                Balls remaining: %d
                Required run rate: %.2f

                Rules:

                1. Use only the supplied match facts.
                2. Do not invent player names.
                3. Do not invent shot types or fielding actions.
                4. Do not invent records or milestones.
                5. Do not confuse the latest delivery with
                   the next innings.
                6. If the match has finished, prioritize
                   the final match result.
                7. If the first innings has finished,
                   mention the chase target where appropriate.
                8. Return plain commentary text only.
                9. Do not include markdown or hashtags.
                """
                .formatted(

                        update.team1(),
                        update.team2(),

                        update.inningsNumber(),
                        update.deliveryBattingTeam(),
                        update.overNumber(),

                        safeText(update.batterName()),
                        safeText(update.bowlerName()),

                        update.outcome(),
                        update.ballRuns(),
                        update.wicket(),

                        safeText(
                                update.dismissedPlayerName()
                        ),

                        safeText(update.dismissalType()),

                        update.deliveryTotalRuns(),
                        update.deliveryTotalWickets(),
                        update.commentary(),

                        update.inningsCompleted(),
                        update.matchCompleted(),
                        safeText(update.result()),

                        update.currentInnings(),
                        update.battingTeam(),
                        update.runs(),
                        update.wickets(),
                        update.target(),
                        update.runsRequired(),
                        update.ballsRemaining(),
                        update.requiredRunRate()
                );
    }

    private String safeText(String value) {

        return value == null || value.isBlank()
                ? "Not applicable"
                : value;
    }
}