package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.dto.AskRequest;
import com.krikbuzz.backend.dto.AskResponse;
import com.krikbuzz.backend.service.CricketAskService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ask")
public class AskController {

    private final CricketAskService cricketAskService;

    public AskController(
            CricketAskService cricketAskService) {

        this.cricketAskService = cricketAskService;
    }

    @PostMapping
    public ResponseEntity<?> askQuestion(
            @Valid @RequestBody AskRequest request) {

        try {

            AskResponse response =
                    cricketAskService.askQuestion(request);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage())
            );
        }
    }
}