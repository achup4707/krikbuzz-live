package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.BallEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface BallEventRepository
        extends JpaRepository<BallEvent, Long> {

    // Existing methods

    List<BallEvent> findByMatchIdOrderByBallNumberAsc(
            String matchId);

    void deleteByMatchId(String matchId);

    Optional<BallEvent> findByMatchIdAndBallNumberAndTimestamp(
            String matchId,
            int ballNumber,
            Instant timestamp);

    // Innings-specific ball history

    List<BallEvent> findByMatchIdAndInningsNumberOrderByInningsBallNumberAsc(
            String matchId, int inningsNumber);

    List<BallEvent> findByInnings_IdOrderByInningsBallNumberAsc(
            Long inningsId);

    // Recent deliveries

    List<BallEvent> findTop6ByMatchIdOrderByBallNumberDesc(
            String matchId);

    List<BallEvent> findTop6ByMatchIdAndInningsNumberOrderByInningsBallNumberDesc(
            String matchId, int inningsNumber);

    Optional<BallEvent> findFirstByMatchIdOrderByBallNumberDesc(
            String matchId);

    // Wickets and boundaries

    List<BallEvent> findByMatchIdAndWicketTrueOrderByBallNumberAsc(
            String matchId);

    List<BallEvent> findByMatchIdAndRunsInOrderByBallNumberAsc(
            String matchId, List<Integer> runs);

    // Player-specific deliveries

    List<BallEvent> findByMatchIdAndBatter_IdOrderByBallNumberAsc(
            String matchId, String playerId);

    List<BallEvent> findByMatchIdAndBowler_IdOrderByBallNumberAsc(
            String matchId, String playerId);

    // Win probability history

    List<BallEvent> findByMatchIdAndTeam1WinProbabilityIsNotNullAndTeam2WinProbabilityIsNotNullOrderByBallNumberAsc(
            String matchId);

    // Delivery lookup and validation

    Optional<BallEvent> findByMatchIdAndBallNumber(
            String matchId, int ballNumber);

    boolean existsByMatchIdAndBallNumber(
            String matchId, int ballNumber);

    long countByMatchId(String matchId);
}