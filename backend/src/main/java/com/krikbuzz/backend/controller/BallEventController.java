
package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.entity.BallEvent;
import com.krikbuzz.backend.repository.BallEventRepository;
import com.krikbuzz.backend.repository.MatchRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class BallEventController {

    private final BallEventRepository ballEventRepository;
    private final MatchRepository matchRepository;

    public BallEventController(
            BallEventRepository ballEventRepository,
            MatchRepository matchRepository) {

        this.ballEventRepository = ballEventRepository;
        this.matchRepository = matchRepository;
    }

    @GetMapping("/{matchId}/balls")
    public ResponseEntity<List<BallEvent>> getBallHistory(
            @PathVariable String matchId) {

        if (!matchRepository.existsById(matchId)) {
            return ResponseEntity.notFound().build();
        }

        List<BallEvent> balls =
                ballEventRepository
                        .findByMatchIdOrderByBallNumberAsc(matchId);

        return ResponseEntity.ok(balls);
    }
}
