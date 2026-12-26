
package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.dto.PredictionStatus;
import com.krikbuzz.backend.service.PredictionStatusService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/matches")
public class PredictionStatusController {

    private final PredictionStatusService predictionStatusService;

    public PredictionStatusController(
            PredictionStatusService predictionStatusService) {

        this.predictionStatusService = predictionStatusService;
    }

    @GetMapping("/{matchId}/prediction-status")
    public ResponseEntity<?> getPredictionStatus(
            @PathVariable String matchId,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = jwt == null
                ? null
                : Long.valueOf(jwt.getSubject());

        try {

            PredictionStatus response =
                    predictionStatusService.getPredictionStatus(
                            matchId,
                            userId
                    );

            return ResponseEntity.ok()
                    .header("Cache-Control", "no-store")
                    .body(response);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
