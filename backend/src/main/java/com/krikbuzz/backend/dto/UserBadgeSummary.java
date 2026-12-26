
package com.krikbuzz.backend.dto;

import java.util.List;

public record UserBadgeSummary(

        Long userId,
        String username,
        int totalBadges,
        int unlockedBadges,
        int lockedBadges,
        double completionPercentage,
        List<BadgeResponse> badges

) {
}
