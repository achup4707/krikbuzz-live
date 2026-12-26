package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.config.PushProperties;
import com.krikbuzz.backend.dto.PushSubscriptionRequest;
import com.krikbuzz.backend.dto.PushPreferencesRequest;
import com.krikbuzz.backend.dto.PushUnsubscribeRequest;
import com.krikbuzz.backend.service.PushSubscriptionService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/push")
public class PushSubscriptionController {

    private final PushSubscriptionService subscriptionService;
    private final PushProperties properties;

    public PushSubscriptionController(
            PushSubscriptionService subscriptionService,
            PushProperties properties) {

        this.subscriptionService = subscriptionService;
        this.properties = properties;
    }

    @GetMapping("/public-key")
    public ResponseEntity<?> getPublicKey() {

        if (!properties.isConfigured()) {

            return ResponseEntity.status(503).body(
                    Map.of(
                            "enabled", false,
                            "message",
                            "Push notifications are unavailable."
                    )
            );
        }

        return ResponseEntity.ok(
                Map.of(
                        "enabled", true,
                        "publicKey", properties.getPublicKey()
                )
        );
    }

    @PostMapping("/subscribe")
    public ResponseEntity<?> subscribe(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody
            PushSubscriptionRequest request) {

        try {
            Long userId =
                    Long.parseLong(jwt.getSubject());

            return ResponseEntity.ok(
                    subscriptionService.subscribe(
                            userId,
                            request
                    )
            );

        } catch (IllegalArgumentException exception) {

            return ResponseEntity.badRequest().body(
                    Map.of("message", exception.getMessage())
            );

        } catch (IllegalStateException exception) {

            return ResponseEntity.status(409).body(
                    Map.of("message", exception.getMessage())
            );
        }
    }

    @PostMapping("/preferences")
    public ResponseEntity<?> updatePreferences(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody
            PushPreferencesRequest request) {

        try {
            Long userId =
                    Long.parseLong(jwt.getSubject());

            return ResponseEntity.ok(
                    subscriptionService.updatePreferences(
                            userId,
                            request
                    )
            );

        } catch (IllegalArgumentException exception) {

            return ResponseEntity.badRequest().body(
                    Map.of("message", exception.getMessage())
            );
        }
    }

    @PostMapping("/unsubscribe")
    public ResponseEntity<?> unsubscribe(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody
            PushUnsubscribeRequest request) {

        Long userId =
                Long.parseLong(jwt.getSubject());

        subscriptionService.unsubscribe(
                userId,
                request.endpoint()
        );

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Push notifications disabled."
                )
        );
    }
}