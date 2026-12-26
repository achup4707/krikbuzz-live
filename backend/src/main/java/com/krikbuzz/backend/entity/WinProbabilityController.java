
package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.dto.WinProbabilityResponse;
import com.krikbuzz.backend.dto.WinProbabilityHistory;

import com.krikbuzz.backend.service.WinProbabilityHistoryService;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/matches")
public class WinProbabilityController {

    private final WinProbabilityHistoryService
            winProbabilityHistoryService;

    public WinProbabilityController(
            WinProbabilityHistoryService
                    winProbabilityHistoryService
    ) {

        this.winProbabilityHistoryService =
                winProbabilityHistoryService;
    }

    // Get current win probability
    @GetMapping("/{matchId}/win-probability")
    public ResponseEntity<?> getWinProbability(
            @PathVariable String matchId
    ) {

        try {

            WinProbabilityResponse response =
                    winProbabilityHistoryService
                            .getCurrentProbability(matchId);

            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .body(response);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(404)
                    .body(Map.of(
                            "message", e.getMessage()
                    ));
        }
    }

    // Get complete win probability history
    @GetMapping("/{matchId}/win-probability/history")
    public ResponseEntity<?> getWinProbabilityHistory(
            @PathVariable String matchId
    ) {

        try {

            WinProbabilityHistory response =
                    winProbabilityHistoryService
                            .getProbabilityHistory(matchId);

            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .body(response);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(404)
                    .body(Map.of(
                            "message", e.getMessage()
                    ));
        }
    }
}
