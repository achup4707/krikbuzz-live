package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.MatchUpdate;
import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.repository.MatchRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.HashMap;
import java.util.Map;

@Service
public class SeriesBroadcastService {

    private static final Logger logger =
            LoggerFactory.getLogger(SeriesBroadcastService.class);

    private final SimpMessagingTemplate messagingTemplate;
    private final MatchRepository matchRepository;

    public SeriesBroadcastService(
            SimpMessagingTemplate messagingTemplate,
            MatchRepository matchRepository) {

        this.messagingTemplate = messagingTemplate;
        this.matchRepository = matchRepository;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void broadcastSeriesUpdate(MatchUpdate update) {

        if (!update.inningsCompleted()
                && !update.matchCompleted()) {
            return;
        }

        try {

            // Retrieve the series associated with this match
            Match match = matchRepository
                    .findById(update.matchId())
                    .orElse(null);

            if (match == null || match.getSeries() == null) {
                return;
            }

            String seriesId = match.getSeries().getId();

            Map<String, Object> payload = new HashMap<>();

            payload.put("matchId", update.matchId());
            payload.put("seriesId", seriesId);

            payload.put(
                    "eventType",
                    update.matchCompleted()
                            ? "MATCH_COMPLETED"
                            : "INNINGS_COMPLETED"
            );

            payload.put("status", update.status());
            payload.put("currentInnings", update.currentInnings());
            payload.put("totalDeliveries", update.totalDeliveries());
            payload.put("winner", update.winner());
            payload.put("result", update.result());
            payload.put("winningMargin", update.winningMargin());
            payload.put("timestamp", update.timestamp());

            // Broadcast to the correct series dynamically
            messagingTemplate.convertAndSend(
                    "/topic/series/" + seriesId,
                    (Object) payload
            );

            logger.info(
                    "Series {} update broadcast for match {}",
                    seriesId,
                    update.matchId()
            );

        } catch (Exception e) {

            logger.error(
                    "Failed to broadcast series update for match {}",
                    update.matchId(),
                    e
            );
        }
    }
}