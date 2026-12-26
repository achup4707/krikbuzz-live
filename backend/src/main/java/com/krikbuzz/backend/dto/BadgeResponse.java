
package com.krikbuzz.backend.dto;

import java.time.Instant;

public record BadgeResponse(

        String badgeId,
        String name,
        String description,
        String icon,
        String category,
        int threshold,
        String rarity,
        int displayOrder,
        boolean unlocked,
        Instant unlockedAt

) {
}
