
package com.krikbuzz.backend.dto;

import java.time.LocalDate;
import java.util.List;

public record SeriesSummary(

        String seriesId,
        String seriesName,
        String format,

        String team1Id,
        String team1Name,
        String team1ShortName,
        String team1FlagCode,

        String team2Id,
        String team2Name,
        String team2ShortName,
        String team2FlagCode,

        LocalDate startDate,
        LocalDate endDate,

        int totalMatches,
        int completedMatches,
        int liveMatches,
        int upcomingMatches,

        int team1Wins,
        int team2Wins,
        int tiedMatches,

        double completionPercentage,

        String status,
        String leadingTeam,
        String winner,
        String result,

        MatchFixture liveMatch,
        MatchFixture nextMatch,

        SeriesBattingStats leadingRunScorer,
        SeriesBowlingStats leadingWicketTaker,

        List<SeriesStandings> standings,
        List<MatchFixture> fixtures

) {
}
