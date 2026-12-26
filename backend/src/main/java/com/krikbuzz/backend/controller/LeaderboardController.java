package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.dto.LeaderboardEntry;
import com.krikbuzz.backend.service.LeaderboardService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    public LeaderboardController(
            LeaderboardService leaderboardService) {

        this.leaderboardService = leaderboardService;
    }

    @GetMapping
    public List<LeaderboardEntry> getLeaderboard() {

        return leaderboardService.getLeaderboard();
    }
}