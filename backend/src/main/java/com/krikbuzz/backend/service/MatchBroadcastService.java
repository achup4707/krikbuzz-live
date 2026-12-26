
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.MatchUpdate;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class MatchBroadcastService {

    private final SimpMessagingTemplate messagingTemplate;

    public MatchBroadcastService(
            SimpMessagingTemplate messagingTemplate) {

        this.messagingTemplate = messagingTemplate;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT)
    public void broadcastMatchUpdate(MatchUpdate update) {

        String destination =
                "/topic/matches/" + update.matchId();

        messagingTemplate.convertAndSend(
                destination, update);

        System.out.println(
                "WEBSOCKET UPDATE SENT: "
                        + destination
                        + " | Score: "
                        + update.runs()
                        + "/"
                        + update.wickets()
        );
    }
}
