package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.MatchNotificationEvent;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class MatchNotificationBroadcastService {

    private final SimpMessagingTemplate messagingTemplate;

    public MatchNotificationBroadcastService(
            SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT)
    public void broadcastNotification(
            MatchNotificationEvent event) {

        messagingTemplate.convertAndSend(
                "/topic/notifications/" + event.matchId(),
                event
        );
    }
}