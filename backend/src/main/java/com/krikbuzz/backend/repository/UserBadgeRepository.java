
package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.UserBadge;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserBadgeRepository
        extends JpaRepository<UserBadge, Long> {

    // Check whether a user already owns a badge
    boolean existsByUser_IdAndBadge_Id(
            Long userId,
            String badgeId
    );

    // Retrieve all badges earned by a user
    List<UserBadge> findByUser_IdOrderByUnlockedAtDesc(
            Long userId
    );

    // Retrieve a specific achievement
    Optional<UserBadge> findByUser_IdAndBadge_Id(
            Long userId,
            String badgeId
    );

    // Count badges earned by a user
    long countByUser_Id(Long userId);

    // Count users who earned a particular badge
    long countByBadge_Id(String badgeId);

    // Retrieve recently unlocked achievements
    List<UserBadge> findTop10ByUser_IdOrderByUnlockedAtDesc(
            Long userId
    );
}
