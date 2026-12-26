package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepository
        extends JpaRepository<Player, String> {

    List<Player> findByTeam_IdOrderByBattingOrderAsc(
            String teamId);

    List<Player> findByTeam_IdAndPlayingXITrueOrderByBattingOrderAsc(
            String teamId);

    List<Player> findByTeam_IdAndPlayingXIFalseOrderByBattingOrderAsc(
            String teamId);

    Optional<Player> findByTeam_IdAndCaptainTrue(
            String teamId);

    Optional<Player> findByTeam_IdAndWicketKeeperTrue(
            String teamId);

    List<Player> findByTeam_IdAndRoleIgnoreCase(
            String teamId, String role);

    List<Player> findByNameContainingIgnoreCase(
            String name);

    long countByTeam_Id(String teamId);
}