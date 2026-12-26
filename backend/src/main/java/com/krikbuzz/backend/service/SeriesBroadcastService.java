
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.MatchUpdate;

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
            LoggerFactory.getLogger(
                    SeriesBroadcastService.class
            );

    private final SimpMessagingTemplate messagingTemplate;

    public SeriesBroadcastService(
            SimpMessagingTemplate messagingTemplate) {

        this.messagingTemplate = messagingTemplate;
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

            Map<String, Object> payload = new HashMap<>();

            payload.put("matchId", update.matchId());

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

            messagingTemplate.convertAndSend(
                    "/topic/series/ind-aus-t20-2026",
                    (Object) payload
            );

            logger.info(
                    "Series update broadcast for match {}",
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
