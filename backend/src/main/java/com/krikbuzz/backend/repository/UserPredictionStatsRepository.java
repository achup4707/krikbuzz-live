package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.UserPredictionStats;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

import java.util.Optional;

@Repository
public interface UserPredictionStatsRepository
        extends JpaRepository<UserPredictionStats, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s FROM UserPredictionStats s
            WHERE s.userId = :userId
            """)
    Optional<UserPredictionStats> findByUserIdForUpdate(
            @Param("userId") Long userId
    );
}