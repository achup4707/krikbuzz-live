
package com.krikbuzz.backend.dto;

import java.time.Instant;

public record SeriesAnalysisResponse(

        Long id,

        String seriesId,

        String seriesName,

        String title,

        String analysis,

        String source,

        int completedMatches,

        int totalMatches,

        String leadingTeam,

        String winner,

        String leadingRunScorer,

        int leadingRuns,

        String leadingWicketTaker,

        int leadingWickets,

        Instant createdAt

) {
}
