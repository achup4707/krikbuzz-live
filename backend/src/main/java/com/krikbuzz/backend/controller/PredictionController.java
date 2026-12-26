package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.dto.PredictionRequest;
import com.krikbuzz.backend.service.PredictionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/predictions")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(
            PredictionService predictionService) {

        this.predictionService = predictionService;
    }

    @PostMapping
    public ResponseEntity<?> submitPrediction(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PredictionRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());

        try {

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(predictionService.submitPrediction(
                            userId, request));

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyPredictions(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                predictionService.getUserPredictions(userId));
    }
}