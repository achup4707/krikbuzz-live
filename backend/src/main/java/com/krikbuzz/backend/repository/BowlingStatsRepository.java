package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.BowlingStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BowlingStatsRepository
        extends JpaRepository<BowlingStats, Long> {

    List<BowlingStats> findByInnings_Id(
            Long inningsId);

    Optional<BowlingStats> findByInnings_IdAndPlayer_Id(
            Long inningsId, String playerId);

    List<BowlingStats> findByInnings_IdAndBallsGreaterThan(
            Long inningsId, int balls);

    List<BowlingStats> findByPlayer_Id(
            String playerId);

    List<BowlingStats> findByInnings_Match_Id(
            String matchId);

    List<BowlingStats> findByInnings_Match_Series_Id(
            String seriesId);

    List<BowlingStats> findByInnings_IdOrderByWicketsDescRunsAsc(
            Long inningsId);

    void deleteByInnings_Match_Id(
            String matchId);
}