package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.ChatMessage;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class ChatBroadcastService {

    private final SimpMessagingTemplate messagingTemplate;

    public ChatBroadcastService(
            SimpMessagingTemplate messagingTemplate) {

        this.messagingTemplate = messagingTemplate;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT)
    public void broadcastChatMessage(ChatMessage message) {

        String destination =
                "/topic/chat/" + message.getMatchId();

        messagingTemplate.convertAndSend(
                destination, message);

        System.out.println(
                "CHAT MESSAGE BROADCAST: "
                        + destination
                        + " | User: "
                        + message.getUsername());
    }
}