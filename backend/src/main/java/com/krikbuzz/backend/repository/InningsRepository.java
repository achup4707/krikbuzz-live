package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.Innings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InningsRepository
        extends JpaRepository<Innings, Long> {

    List<Innings> findByMatch_IdOrderByInningsNumberAsc(
            String matchId);

    Optional<Innings> findByMatch_IdAndInningsNumber(
            String matchId, int inningsNumber);

    Optional<Innings> findByMatch_IdAndStatus(
            String matchId, String status);

    List<Innings> findByBattingTeam_Id(
            String teamId);

    List<Innings> findByBowlingTeam_Id(
            String teamId);

    boolean existsByMatch_IdAndInningsNumber(
            String matchId, int inningsNumber);

    void deleteByMatch_Id(String matchId);
}