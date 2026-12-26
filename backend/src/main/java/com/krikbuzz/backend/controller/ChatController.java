package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.dto.ChatMessageRequest;
import com.krikbuzz.backend.service.ChatService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // Send a new chat message
    @PostMapping
    public ResponseEntity<?> sendMessage(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChatMessageRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());

        try {
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(chatService.sendMessage(userId, request));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Retrieve chat history for a match
    @GetMapping("/{matchId}")
    public ResponseEntity<?> getChatHistory(
            @PathVariable String matchId) {

        try {
            return ResponseEntity.ok(
                    chatService.getChatHistory(matchId));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}