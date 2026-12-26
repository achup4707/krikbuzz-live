package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.dto.PlayerProfile;
import com.krikbuzz.backend.dto.TeamSquad;
import com.krikbuzz.backend.service.PlayerService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    // Retrieve all players
    @GetMapping("/players")
    public ResponseEntity<List<PlayerProfile>> getAllPlayers() {

        return ResponseEntity.ok(
                playerService.getAllPlayers()
        );
    }

    // Retrieve an individual player
    @GetMapping("/players/{playerId}")
    public ResponseEntity<?> getPlayerById(
            @PathVariable String playerId
    ) {

        try {

            return ResponseEntity.ok(
                    playerService.getPlayerById(playerId)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Search players by name
    @GetMapping("/players/search")
    public ResponseEntity<List<PlayerProfile>> searchPlayers(
            @RequestParam(defaultValue = "") String name
    ) {

        return ResponseEntity.ok(
                playerService.searchPlayers(name)
        );
    }

    // Retrieve all players belonging to a team
    @GetMapping("/teams/{teamId}/players")
    public ResponseEntity<?> getPlayersByTeam(
            @PathVariable String teamId
    ) {

        try {

            return ResponseEntity.ok(
                    playerService.getPlayersByTeam(teamId)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Retrieve a complete team squad
    @GetMapping("/teams/{teamId}/squad")
    public ResponseEntity<?> getTeamSquad(
            @PathVariable String teamId
    ) {

        try {

            return ResponseEntity.ok(
                    playerService.getTeamSquad(teamId)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Retrieve all team squads
    @GetMapping("/teams/squads")
    public ResponseEntity<List<TeamSquad>> getAllTeamSquads() {

        return ResponseEntity.ok(
                playerService.getAllTeamSquads()
        );
    }
}