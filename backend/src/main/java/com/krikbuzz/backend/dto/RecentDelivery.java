
package com.krikbuzz.backend.dto;

import java.time.Instant;

public record RecentDelivery(

        int ballNumber,
        int inningsNumber,
        int inningsBallNumber,
        String overNumber,

        String batterId,
        String batterName,
        String bowlerId,
        String bowlerName,

        int runs,
        boolean wicket,
        String outcome,

        String dismissedPlayerId,
        String dismissedPlayerName,
        String dismissalType,

        int totalRuns,
        int totalWickets,

        String commentary,
        String aiCommentary,

        Instant timestamp

) {
}
