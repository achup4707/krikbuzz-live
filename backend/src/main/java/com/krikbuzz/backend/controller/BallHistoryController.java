
package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.service.BallHistoryService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/matches/{matchId}/history")
public class BallHistoryController {

    private final BallHistoryService ballHistoryService;

    public BallHistoryController(
            BallHistoryService ballHistoryService) {

        this.ballHistoryService = ballHistoryService;
    }

    // Get all deliveries
    @GetMapping
    public ResponseEntity<?> getMatchHistory(
            @PathVariable String matchId) {

        try {

            return ResponseEntity.ok(
                    ballHistoryService.getMatchHistory(matchId)
            );

        } catch (IllegalArgumentException e) {

            return handleError(e);
        }
    }

    // Get deliveries of a specific innings
    @GetMapping("/innings/{inningsNumber}")
    public ResponseEntity<?> getInningsHistory(
            @PathVariable String matchId,
            @PathVariable int inningsNumber) {

        try {

            return ResponseEntity.ok(
                    ballHistoryService.getInningsHistory(
                            matchId,
                            inningsNumber
                    )
            );

        } catch (IllegalArgumentException e) {

            return handleError(e);
        }
    }

    // Get all wickets
    @GetMapping("/wickets")
    public ResponseEntity<?> getWickets(
            @PathVariable String matchId) {

        try {

            return ResponseEntity.ok(
                    ballHistoryService.getWickets(matchId)
            );

        } catch (IllegalArgumentException e) {

            return handleError(e);
        }
    }

    // Get all fours and sixes
    @GetMapping("/boundaries")
    public ResponseEntity<?> getBoundaries(
            @PathVariable String matchId) {

        try {

            return ResponseEntity.ok(
                    ballHistoryService.getBoundaries(matchId)
            );

        } catch (IllegalArgumentException e) {

            return handleError(e);
        }
    }

    // Handle invalid match IDs and innings numbers
    private ResponseEntity<?> handleError(
            IllegalArgumentException e) {

        HttpStatus status =
                e.getMessage().startsWith("Match not found:")
                        ? HttpStatus.NOT_FOUND
                        : HttpStatus.BAD_REQUEST;

        return ResponseEntity
                .status(status)
                .body(Map.of("message", e.getMessage()));
    }
}
