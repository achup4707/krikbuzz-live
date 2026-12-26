
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.MatchFixture;
import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.SeriesRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchActivationService {

    private static final Logger log =
            LoggerFactory.getLogger(
                    MatchActivationService.class
            );

    private final MatchRepository matchRepository;
    private final SeriesRepository seriesRepository;

    private final MatchLifecycleService matchLifecycleService;
    private final MatchSchedulingService matchSchedulingService;
    private final SeriesManagementService seriesManagementService;

    public MatchActivationService(
            MatchRepository matchRepository,
            SeriesRepository seriesRepository,
            MatchLifecycleService matchLifecycleService,
            MatchSchedulingService matchSchedulingService,
            SeriesManagementService seriesManagementService
    ) {

        this.matchRepository = matchRepository;
        this.seriesRepository = seriesRepository;

        this.matchLifecycleService = matchLifecycleService;
        this.matchSchedulingService = matchSchedulingService;
        this.seriesManagementService = seriesManagementService;
    }

    // ==========================================
    // START NEXT MATCH IN THE SERIES
    // ==========================================

    @Transactional
    public synchronized MatchFixture startNextMatch(
            String seriesId
    ) {

        validateSeries(seriesId);

        ensureNoLiveMatch(seriesId);

        Match nextMatch = matchRepository
                .findFirstBySeries_IdAndStatusOrderByMatchNumberAsc(
                        seriesId,
                        "UPCOMING"
                )
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No upcoming matches remaining"
                        )
                );

        return activateMatch(nextMatch.getId());
    }

    // ==========================================
    // START A SPECIFIC MATCH
    // ==========================================

    @Transactional
    public synchronized MatchFixture startMatch(
            String matchId
    ) {

        Match match = matchRepository
                .findById(matchId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Match not found"
                        )
                );

        if (match.getSeries() == null) {

            throw new IllegalStateException(
                    "Match does not belong to a series"
            );
        }

        if (!"UPCOMING".equals(match.getStatus())) {

            throw new IllegalStateException(
                    "Only upcoming matches can be started"
            );
        }

        String seriesId = match.getSeries().getId();

        ensureNoLiveMatch(seriesId);

        Match nextMatch = matchRepository
                .findFirstBySeries_IdAndStatusOrderByMatchNumberAsc(
                        seriesId,
                        "UPCOMING"
                )
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No upcoming matches remaining"
                        )
                );

        // Prevent skipping matches
        if (!nextMatch.getId().equals(matchId)) {

            throw new IllegalStateException(
                    "Matches must be played in sequence. "
                            + "Next available match: "
                            + nextMatch.getId()
            );
        }

        return activateMatch(matchId);
    }

    // ==========================================
    // ACTIVATE MATCH
    // ==========================================

    private MatchFixture activateMatch(
            String matchId
    ) {

        // Existing lifecycle service initializes
        // the first innings and player statistics
        Match startedMatch =
                matchLifecycleService.startMatch(
                        matchId
                );

        String seriesId =
                startedMatch.getSeries().getId();

        // Update series status and standings
        seriesManagementService.updateSeriesStatus(
                seriesId
        );

        log.info(
                "Activated match {} - T20 number {}",
                startedMatch.getId(),
                startedMatch.getMatchNumber()
        );

        return matchSchedulingService.getFixtureById(
                startedMatch.getId()
        );
    }

    // ==========================================
    // VALIDATION METHODS
    // ==========================================

    private void validateSeries(
            String seriesId
    ) {

        if (!seriesRepository.existsById(seriesId)) {

            throw new IllegalArgumentException(
                    "Series not found"
            );
        }
    }

    private void ensureNoLiveMatch(
            String seriesId
    ) {

        long liveMatches = matchRepository
                .countBySeries_IdAndStatus(
                        seriesId,
                        "LIVE"
                );

        if (liveMatches > 0) {

            throw new IllegalStateException(
                    "A match is already live in this series. "
                            + "Wait until it is completed."
            );
        }
    }
}
