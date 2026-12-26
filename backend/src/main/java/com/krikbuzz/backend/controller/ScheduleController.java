
package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.service.MatchSchedulingService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    private final MatchSchedulingService matchSchedulingService;

    public ScheduleController(
            MatchSchedulingService matchSchedulingService
    ) {

        this.matchSchedulingService =
                matchSchedulingService;
    }

    // Retrieve all fixtures or filter by status
    @GetMapping
    public ResponseEntity<?> getSchedule(
            @RequestParam(defaultValue = "ALL")
            String status
    ) {

        try {

            return ResponseEntity.ok(
                    matchSchedulingService
                            .getFixturesByStatus(status)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message", e.getMessage()
                    ));
        }
    }

    // Retrieve a particular fixture
    @GetMapping("/{matchId}")
    public ResponseEntity<?> getFixture(
            @PathVariable String matchId
    ) {

        try {

            return ResponseEntity.ok(
                    matchSchedulingService
                            .getFixtureById(matchId)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(404)
                    .body(Map.of(
                            "message", e.getMessage()
                    ));
        }
    }
}
