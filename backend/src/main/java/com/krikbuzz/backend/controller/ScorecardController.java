package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.dto.MatchScorecard;
import com.krikbuzz.backend.dto.InningsScorecard;
import com.krikbuzz.backend.service.ScorecardService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/matches")
public class ScorecardController {

    private final ScorecardService scorecardService;

    public ScorecardController(
            ScorecardService scorecardService
    ) {
        this.scorecardService = scorecardService;
    }

    // Retrieve complete match scorecard
    @GetMapping("/{matchId}/scorecard")
    public ResponseEntity<?> getMatchScorecard(
            @PathVariable String matchId
    ) {

        try {

            MatchScorecard scorecard =
                    scorecardService.getMatchScorecard(matchId);

            return ResponseEntity.ok(scorecard);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Retrieve a specific innings scorecard
    @GetMapping("/{matchId}/innings/{inningsNumber}/scorecard")
    public ResponseEntity<?> getInningsScorecard(
            @PathVariable String matchId,
            @PathVariable int inningsNumber
    ) {

        if (inningsNumber < 1 || inningsNumber > 2) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "message",
                            "Innings number must be 1 or 2"
                    ));
        }

        try {

            InningsScorecard scorecard =
                    scorecardService.getInningsScorecard(
                            matchId,
                            inningsNumber
                    );

            return ResponseEntity.ok(scorecard);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}