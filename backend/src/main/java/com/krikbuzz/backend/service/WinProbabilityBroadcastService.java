
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.MatchUpdate;
import com.krikbuzz.backend.dto.WinProbabilityResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class WinProbabilityBroadcastService {

    private static final Logger log =
            LoggerFactory.getLogger(
                    WinProbabilityBroadcastService.class
            );

    private final WinProbabilityHistoryService
            winProbabilityHistoryService;

    private final SimpMessagingTemplate messagingTemplate;

    public WinProbabilityBroadcastService(
            WinProbabilityHistoryService
                    winProbabilityHistoryService,
            SimpMessagingTemplate messagingTemplate
    ) {

        this.winProbabilityHistoryService =
                winProbabilityHistoryService;

        this.messagingTemplate = messagingTemplate;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    @Transactional(
            propagation = Propagation.REQUIRES_NEW,
            readOnly = true,
            isolation = org.springframework.transaction
                    .annotation.Isolation.REPEATABLE_READ
    )
    public void broadcastWinProbability(
            MatchUpdate update
    ) {

        try {

            WinProbabilityResponse probability =
                    winProbabilityHistoryService
                            .getCurrentProbability(
                                    update.matchId()
                            );

            String destination =
                    "/topic/probability/"
                            + update.matchId();

            messagingTemplate.convertAndSend(
                    destination,
                    (Object) probability
            );

            log.debug(
                    "Win probability broadcast for {}: {}% vs {}%",
                    update.matchId(),
                    probability.team1WinProbability(),
                    probability.team2WinProbability()
            );

        } catch (Exception exception) {

            log.error(
                    "Failed to broadcast win probability for match {}",
                    update.matchId(),
                    exception
            );
        }
    }
}
