
package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.dto.MatchAnalysisResponse;
import com.krikbuzz.backend.dto.PlayerOfMatchResponse;

import com.krikbuzz.backend.repository.MatchRepository;

import com.krikbuzz.backend.service.MatchAnalysisService;
import com.krikbuzz.backend.service.PlayerOfMatchService;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/matches/{matchId}")
public class MatchAnalysisController {

    private static final Set<String> ALLOWED_TYPES =
            Set.of(
                    "POWERPLAY_ANALYSIS",
                    "MID_INNINGS_ANALYSIS",
                    "DEATH_OVERS_ANALYSIS",
                    "MOMENTUM_SHIFT",
                    "INNINGS_SUMMARY",
                    "MATCH_SUMMARY"
            );

    private final MatchRepository matchRepository;
    private final MatchAnalysisService analysisService;
    private final PlayerOfMatchService playerOfMatchService;

    public MatchAnalysisController(
            MatchRepository matchRepository,
            MatchAnalysisService analysisService,
            PlayerOfMatchService playerOfMatchService
    ) {

        this.matchRepository = matchRepository;
        this.analysisService = analysisService;
        this.playerOfMatchService = playerOfMatchService;
    }

    // ==========================================
    // GET ALL MATCH ANALYSIS
    // ==========================================

    @GetMapping("/analysis")
    public ResponseEntity<?> getMatchAnalysis(
            @PathVariable String matchId
    ) {

        if (!matchRepository.existsById(matchId)) {

            return ResponseEntity.notFound().build();
        }

        List<MatchAnalysisResponse> analysis =
                analysisService.getMatchAnalysis(matchId);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(analysis);
    }

    // ==========================================
    // GET LATEST MATCH ANALYSIS
    // ==========================================

    @GetMapping("/analysis/latest")
    public ResponseEntity<?> getLatestAnalysis(
            @PathVariable String matchId
    ) {

        if (!matchRepository.existsById(matchId)) {

            return ResponseEntity.notFound().build();
        }

        var analysis =
                analysisService.getLatestAnalysis(matchId);

        if (analysis.isEmpty()) {

            return ResponseEntity.noContent()
                    .cacheControl(CacheControl.noStore())
                    .build();
        }

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(analysis.get());
    }

    // ==========================================
    // GET ANALYSIS BY TYPE
    // ==========================================

    @GetMapping("/analysis/type/{analysisType}")
    public ResponseEntity<?> getAnalysisByType(

            @PathVariable String matchId,

            @PathVariable String analysisType
    ) {

        if (!matchRepository.existsById(matchId)) {

            return ResponseEntity.notFound().build();
        }

        if (!ALLOWED_TYPES.contains(analysisType)) {

            return ResponseEntity.badRequest()
                    .body(
                            Map.of(
                                    "message",
                                    "Invalid analysis type."
                            )
                    );
        }

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(
                        analysisService.getAnalysisByType(
                                matchId,
                                analysisType
                        )
                );
    }

    // ==========================================
    // GET PLAYER OF THE MATCH
    // ==========================================

    @GetMapping("/player-of-match")
    public ResponseEntity<?> getPlayerOfMatch(
            @PathVariable String matchId
    ) {

        var match =
                matchRepository.findById(matchId);

        if (match.isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        if (!"COMPLETED".equals(
                match.get().getStatus()
        )) {

            return ResponseEntity.noContent()
                    .cacheControl(CacheControl.noStore())
                    .build();
        }

        try {

            PlayerOfMatchResponse response =
                    playerOfMatchService
                            .getPlayerOfMatch(matchId);

            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .body(response);

        } catch (IllegalStateException exception) {

            return ResponseEntity.status(409)
                    .body(
                            Map.of(
                                    "message",
                                    exception.getMessage()
                            )
                    );
        }
    }
}

