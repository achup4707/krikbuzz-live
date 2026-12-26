
package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.service.MatchActivationService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class MatchActivationController {

    private final MatchActivationService matchActivationService;

    private final String demoControlKey;

    public MatchActivationController(
            MatchActivationService matchActivationService,

            @Value("${demo.control.key:}")
            String demoControlKey
    ) {

        this.matchActivationService =
                matchActivationService;

        this.demoControlKey = demoControlKey;
    }

    // Start the next upcoming match
    @PostMapping("/series/{seriesId}/start-next")
    public synchronized ResponseEntity<?> startNextMatch(
            @PathVariable String seriesId,

            @RequestHeader(
                    value = "X-Demo-Control-Key",
                    required = false
            )
            String providedKey
    ) {

        if (!isAuthorized(providedKey)) {

            return ResponseEntity.status(403)
                    .body(Map.of(
                            "message",
                            "Demo control access denied"
                    ));
        }

        try {

            return ResponseEntity.ok(
                    matchActivationService
                            .startNextMatch(seriesId)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(404)
                    .body(Map.of(
                            "message", e.getMessage()
                    ));

        } catch (IllegalStateException e) {

            return ResponseEntity.status(409)
                    .body(Map.of(
                            "message", e.getMessage()
                    ));
        }
    }

    // Start a specific upcoming match
    @PostMapping("/matches/{matchId}/start")
    public synchronized ResponseEntity<?> startMatch(
            @PathVariable String matchId,

            @RequestHeader(
                    value = "X-Demo-Control-Key",
                    required = false
            )
            String providedKey
    ) {

        if (!isAuthorized(providedKey)) {

            return ResponseEntity.status(403)
                    .body(Map.of(
                            "message",
                            "Demo control access denied"
                    ));
        }

        try {

            return ResponseEntity.ok(
                    matchActivationService
                            .startMatch(matchId)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(404)
                    .body(Map.of(
                            "message", e.getMessage()
                    ));

        } catch (IllegalStateException e) {

            return ResponseEntity.status(409)
                    .body(Map.of(
                            "message", e.getMessage()
                    ));
        }
    }

    // Verify the demo-control credential
    private boolean isAuthorized(
            String providedKey
    ) {

        if (demoControlKey == null
                || demoControlKey.isBlank()
                || providedKey == null
                || providedKey.isBlank()) {

            return false;
        }

        return MessageDigest.isEqual(
                demoControlKey.getBytes(
                        StandardCharsets.UTF_8
                ),
                providedKey.getBytes(
                        StandardCharsets.UTF_8
                )
        );
    }
}
