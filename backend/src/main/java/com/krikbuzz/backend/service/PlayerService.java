package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.PlayerProfile;
import com.krikbuzz.backend.dto.TeamSquad;

import com.krikbuzz.backend.entity.Player;
import com.krikbuzz.backend.entity.Team;

import com.krikbuzz.backend.repository.PlayerRepository;
import com.krikbuzz.backend.repository.TeamRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;

    public PlayerService(
            PlayerRepository playerRepository,
            TeamRepository teamRepository
    ) {
        this.playerRepository = playerRepository;
        this.teamRepository = teamRepository;
    }

    // Retrieve all players
    public List<PlayerProfile> getAllPlayers() {

        return playerRepository.findAll()
                .stream()
                .sorted(
                        Comparator.comparing(
                                (Player player) ->
                                        player.getTeam().getName()
                        ).thenComparingInt(
                                Player::getBattingOrder
                        )
                )
                .map(this::buildPlayerProfile)
                .toList();
    }

    // Retrieve an individual player
    public PlayerProfile getPlayerById(String playerId) {

        Player player = playerRepository
                .findById(playerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Player not found"
                        ));

        return buildPlayerProfile(player);
    }

    // Search players by name
    public List<PlayerProfile> searchPlayers(String name) {

        if (name == null || name.isBlank()) {
            return getAllPlayers();
        }

        return playerRepository
                .findByNameContainingIgnoreCase(name.strip())
                .stream()
                .sorted(Comparator.comparing(Player::getName))
                .map(this::buildPlayerProfile)
                .toList();
    }

    // Retrieve all players belonging to a team
    public List<PlayerProfile> getPlayersByTeam(
            String teamId
    ) {

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Team not found"
                        ));

        return playerRepository
                .findByTeam_IdOrderByBattingOrderAsc(
                        team.getId()
                )
                .stream()
                .map(this::buildPlayerProfile)
                .toList();
    }

    // Retrieve a complete team squad
    public TeamSquad getTeamSquad(String teamId) {

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Team not found"
                        ));

        List<PlayerProfile> playingXI =
                playerRepository
                        .findByTeam_IdAndPlayingXITrueOrderByBattingOrderAsc(
                                teamId
                        )
                        .stream()
                        .map(this::buildPlayerProfile)
                        .toList();

        List<PlayerProfile> reserves =
                playerRepository
                        .findByTeam_IdAndPlayingXIFalseOrderByBattingOrderAsc(
                                teamId
                        )
                        .stream()
                        .map(this::buildPlayerProfile)
                        .toList();

        PlayerProfile captain = playingXI.stream()
                .filter(PlayerProfile::captain)
                .findFirst()
                .orElse(null);

        PlayerProfile wicketKeeper = playingXI.stream()
                .filter(PlayerProfile::wicketKeeper)
                .findFirst()
                .orElse(null);

        return new TeamSquad(

                team.getId(),
                team.getName(),
                team.getShortName(),
                team.getCountry(),
                team.getFlagCode(),

                team.getPrimaryColor(),
                team.getSecondaryColor(),

                playingXI.size() + reserves.size(),
                playingXI.size(),
                reserves.size(),

                captain,
                wicketKeeper,

                playingXI,
                reserves
        );
    }

    // Retrieve all team squads
    public List<TeamSquad> getAllTeamSquads() {

        return teamRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Team::getName))
                .map(team -> getTeamSquad(team.getId()))
                .toList();
    }

    // Convert a Player entity into a PlayerProfile DTO
    private PlayerProfile buildPlayerProfile(Player player) {

        Team team = player.getTeam();

        return new PlayerProfile(

                player.getId(),
                player.getName(),
                player.getImageUrl(),

                team.getId(),
                team.getName(),
                team.getShortName(),
                team.getFlagCode(),

                player.getRole(),
                player.getBattingStyle(),
                player.getBowlingStyle(),

                player.getJerseyNumber(),
                player.getBattingOrder(),

                player.isPlayingXI(),
                player.isCaptain(),
                player.isWicketKeeper()
        );
    }
}