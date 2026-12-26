package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.Match;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface MatchRepository
        extends JpaRepository<Match, String> {

    // Existing database locking method

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Match m WHERE m.id = :id")
    Optional<Match> findByIdForUpdate(
            @Param("id") String id);

    // Match status queries

    List<Match> findByStatus(String status);

    List<Match> findByStatusOrderByScheduledAtAsc(
            String status);

    List<Match> findAllByOrderByScheduledAtAsc();

    // Series queries

    List<Match> findBySeries_IdOrderByMatchNumberAsc(
            String seriesId);

    List<Match> findBySeries_IdAndStatusOrderByMatchNumberAsc(
            String seriesId, String status);

    Optional<Match> findBySeries_IdAndMatchNumber(
            String seriesId, int matchNumber);

    long countBySeries_IdAndStatus(
            String seriesId, String status);

    long countBySeries_IdAndWinnerAndStatus(
            String seriesId, String winner, String status);

    // Scheduling queries

    List<Match> findByStatusAndScheduledAtLessThanEqualOrderByScheduledAtAsc(
            String status, Instant scheduledAt);

    Optional<Match> findFirstBySeries_IdAndStatusOrderByMatchNumberAsc(
            String seriesId, String status);

    // Team queries

    List<Match> findByTeam1OrTeam2(
            String team1, String team2);
}