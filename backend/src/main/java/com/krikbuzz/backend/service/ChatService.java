package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.ChatMessageRequest;
import com.krikbuzz.backend.entity.ChatMessage;
import com.krikbuzz.backend.entity.User;
import com.krikbuzz.backend.repository.ChatMessageRepository;
import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.UserRepository;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final ChatModerationService chatModerationService;
    private final ApplicationEventPublisher eventPublisher;
    private final TransactionTemplate transactionTemplate;

    public ChatService(
            ChatMessageRepository chatMessageRepository,
            MatchRepository matchRepository,
            UserRepository userRepository,
            ChatModerationService chatModerationService,
            ApplicationEventPublisher eventPublisher,
            PlatformTransactionManager transactionManager) {

        this.chatMessageRepository = chatMessageRepository;
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
        this.chatModerationService = chatModerationService;
        this.eventPublisher = eventPublisher;

        this.transactionTemplate =
                new TransactionTemplate(transactionManager);
    }

    public ChatMessage sendMessage(
            Long userId,
            ChatMessageRequest request) {

        // Step 1: Validate match
        if (!matchRepository.existsById(request.getMatchId())) {
            throw new IllegalArgumentException("Match not found");
        }

        // Step 2: Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        // Step 3: Perform moderation outside the transaction
        if (!chatModerationService.isAllowed(request.getMessage())) {
            throw new IllegalArgumentException(
                    "Message rejected by moderation");
        }

        // Step 4: Start database transaction
        return transactionTemplate.execute(status -> {

            ChatMessage chatMessage = new ChatMessage();

            chatMessage.setMatchId(request.getMatchId());
            chatMessage.setUserId(user.getId());
            chatMessage.setUsername(user.getUsername());
            chatMessage.setMessage(request.getMessage().strip());
            chatMessage.setTimestamp(Instant.now());

            // Step 5: Save approved message
            ChatMessage savedMessage =
                    chatMessageRepository.save(chatMessage);

            // Step 6: Publish event for WebSocket broadcast
            eventPublisher.publishEvent(savedMessage);

            return savedMessage;
        });
    }

    @Transactional(readOnly = true)
    public List<ChatMessage> getChatHistory(String matchId) {

        if (!matchRepository.existsById(matchId)) {
            throw new IllegalArgumentException("Match not found");
        }

        List<ChatMessage> messages = new ArrayList<>(
                chatMessageRepository
                        .findTop50ByMatchIdOrderByTimestampDescIdDesc(
                                matchId)
        );

        Collections.reverse(messages);

        return messages;
    }
}