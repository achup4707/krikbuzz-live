package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.BattingStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BattingStatsRepository
        extends JpaRepository<BattingStats, Long> {

    List<BattingStats> findByInnings_IdOrderByBattingPositionAsc(
            Long inningsId);

    Optional<BattingStats> findByInnings_IdAndPlayer_Id(
            Long inningsId, String playerId);

    List<BattingStats> findByInnings_IdAndHasBattedTrueAndDismissedFalse(
            Long inningsId);

    List<BattingStats> findByPlayer_Id(
            String playerId);

    List<BattingStats> findByInnings_Match_Id(
            String matchId);

    List<BattingStats> findByInnings_Match_Series_Id(
            String seriesId);

    List<BattingStats> findByInnings_IdOrderByRunsDesc(
            Long inningsId);

    void deleteByInnings_Match_Id(
            String matchId);
}