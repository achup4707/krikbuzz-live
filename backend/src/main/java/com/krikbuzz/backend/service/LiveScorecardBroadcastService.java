
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.LiveMatchResponse;
import com.krikbuzz.backend.dto.MatchUpdate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class LiveScorecardBroadcastService {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    LiveScorecardBroadcastService.class
            );

    private final LiveMatchService liveMatchService;

    private final SimpMessagingTemplate messagingTemplate;

    public LiveScorecardBroadcastService(
            LiveMatchService liveMatchService,
            SimpMessagingTemplate messagingTemplate) {

        this.liveMatchService = liveMatchService;
        this.messagingTemplate = messagingTemplate;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void broadcastLiveScorecard(MatchUpdate update) {

        try {

            String matchId = update.matchId();

            LiveMatchResponse response =
                    liveMatchService.getLiveMatch(matchId);

            messagingTemplate.convertAndSend(
                    "/topic/scorecard/" + matchId,
                    response
            );

            logger.debug(
                    "Live scorecard broadcast for match {}",
                    matchId
            );

        } catch (Exception e) {

            logger.error(
                    "Failed to broadcast live scorecard for match {}",
                    update.matchId(),
                    e
            );
        }
    }
}
