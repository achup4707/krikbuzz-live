
package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.dto.LiveMatchResponse;
import com.krikbuzz.backend.service.LiveMatchService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/matches")
public class LiveMatchController {

    private final LiveMatchService liveMatchService;

    public LiveMatchController(
            LiveMatchService liveMatchService) {

        this.liveMatchService = liveMatchService;
    }

    @GetMapping("/{matchId}/live")
    public ResponseEntity<?> getLiveMatch(
            @PathVariable String matchId) {

        try {

            LiveMatchResponse response =
                    liveMatchService.getLiveMatch(matchId);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
