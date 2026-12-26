
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.BadgeResponse;
import com.krikbuzz.backend.dto.UserBadgeSummary;

import com.krikbuzz.backend.entity.Badge;
import com.krikbuzz.backend.entity.User;
import com.krikbuzz.backend.entity.UserBadge;

import com.krikbuzz.backend.repository.BadgeRepository;
import com.krikbuzz.backend.repository.UserBadgeRepository;
import com.krikbuzz.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BadgeService {

    private final BadgeRepository badgeRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final UserRepository userRepository;

    public BadgeService(
            BadgeRepository badgeRepository,
            UserBadgeRepository userBadgeRepository,
            UserRepository userRepository
    ) {

        this.badgeRepository = badgeRepository;
        this.userBadgeRepository = userBadgeRepository;
        this.userRepository = userRepository;
    }

    // ==========================================
    // GET ALL AVAILABLE BADGES
    // ==========================================

    @Transactional(readOnly = true)
    public List<BadgeResponse> getAllBadges() {

        List<BadgeResponse> responses = new ArrayList<>();

        for (Badge badge :
                badgeRepository
                        .findAllByOrderByDisplayOrderAsc()) {

            responses.add(toBadgeResponse(badge, null));
        }

        return responses;
    }

    // ==========================================
    // GET USER ACHIEVEMENT SUMMARY
    // ==========================================

    @Transactional(readOnly = true)
    public UserBadgeSummary getUserBadgeSummary(
            Long userId
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found: " + userId
                        )
                );

        List<Badge> allBadges =
                badgeRepository
                        .findAllByOrderByDisplayOrderAsc();

        List<UserBadge> earnedBadges =
                userBadgeRepository
                        .findByUser_IdOrderByUnlockedAtDesc(
                                userId
                        );

        Map<String, UserBadge> earnedBadgeMap =
                new HashMap<>();

        for (UserBadge userBadge : earnedBadges) {

            earnedBadgeMap.put(
                    userBadge.getBadge().getId(),
                    userBadge
            );
        }

        List<BadgeResponse> responses =
                new ArrayList<>();

        int unlockedCount = 0;

        for (Badge badge : allBadges) {

            UserBadge earnedBadge =
                    earnedBadgeMap.get(badge.getId());

            if (earnedBadge != null) {

                unlockedCount++;
            }

            responses.add(
                    toBadgeResponse(badge, earnedBadge)
            );
        }

        int totalBadges = allBadges.size();

        int lockedCount =
                totalBadges - unlockedCount;

        double completionPercentage =
                totalBadges == 0
                        ? 0.0
                        : unlockedCount * 100.0
                        / totalBadges;

        completionPercentage =
                Math.round(
                        completionPercentage * 100.0
                ) / 100.0;

        return new UserBadgeSummary(

                user.getId(),
                user.getUsername(),
                totalBadges,
                unlockedCount,
                lockedCount,
                completionPercentage,
                responses
        );
    }

    // ==========================================
    // GET ONLY UNLOCKED BADGES
    // ==========================================

    @Transactional(readOnly = true)
    public List<BadgeResponse> getUnlockedBadges(
            Long userId
    ) {

        List<BadgeResponse> responses =
                new ArrayList<>();

        List<UserBadge> earnedBadges =
                userBadgeRepository
                        .findByUser_IdOrderByUnlockedAtDesc(
                                userId
                        );

        for (UserBadge userBadge : earnedBadges) {

            responses.add(
                    toBadgeResponse(
                            userBadge.getBadge(),
                            userBadge
                    )
            );
        }

        return responses;
    }

    // ==========================================
    // GET RECENTLY UNLOCKED BADGES
    // ==========================================

    @Transactional(readOnly = true)
    public List<BadgeResponse> getRecentBadges(
            Long userId
    ) {

        List<BadgeResponse> responses =
                new ArrayList<>();

        List<UserBadge> recentBadges =
                userBadgeRepository
                        .findTop10ByUser_IdOrderByUnlockedAtDesc(
                                userId
                        );

        for (UserBadge userBadge : recentBadges) {

            responses.add(
                    toBadgeResponse(
                            userBadge.getBadge(),
                            userBadge
                    )
            );
        }

        return responses;
    }

    // ==========================================
    // CONVERT ENTITY TO DTO
    // ==========================================

    private BadgeResponse toBadgeResponse(
            Badge badge,
            UserBadge userBadge
    ) {

        return new BadgeResponse(

                badge.getId(),
                badge.getName(),
                badge.getDescription(),
                badge.getIcon(),
                badge.getCategory(),
                badge.getThreshold(),
                badge.getRarity(),
                badge.getDisplayOrder(),

                userBadge != null,

                userBadge != null
                        ? userBadge.getUnlockedAt()
                        : null
        );
    }
}
