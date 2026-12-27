package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.repository.MatchRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
public class AutomaticMatchService {

    private static final Logger log =
            LoggerFactory.getLogger(AutomaticMatchService.class);

    private static final long BREAK_SECONDS = 60;

    private final MatchRepository matchRepository;
    private final MatchActivationService matchActivationService;
    private final VisitorActivityService visitorActivityService;
    private final SeriesRepetitionService seriesRepetitionService;

    public AutomaticMatchService(
            MatchRepository matchRepository,
            MatchActivationService matchActivationService,
            VisitorActivityService visitorActivityService,
            SeriesRepetitionService seriesRepetitionService) {

        this.matchRepository = matchRepository;
        this.matchActivationService = matchActivationService;
        this.visitorActivityService = visitorActivityService;
        this.seriesRepetitionService = seriesRepetitionService;
    }

    @Scheduled(fixedDelay = 5000, initialDelay = 30000)
    public void startNextMatchAutomatically() {

        if (!visitorActivityService.hasActiveVisitors()) {
            return;
        }

        try {

            // Do not start another match while one is live
            if (!matchRepository.findByStatus("LIVE").isEmpty()) {
                return;
            }

            // Find the most recently completed match
            Match lastCompletedMatch = matchRepository
                    .findByStatus("COMPLETED")
                    .stream()
                    .filter(match -> match.getCompletedAt() != null)
                    .max(Comparator.comparing(Match::getCompletedAt))
                    .orElse(null);

            // Maintain a minimum 60-second break
            if (lastCompletedMatch != null &&
                    Instant.now().isBefore(
                            lastCompletedMatch.getCompletedAt()
                                    .plusSeconds(BREAK_SECONDS))) {
                return;
            }

            // Find the next upcoming match
            List<Match> upcomingMatches = matchRepository
                    .findByStatusOrderByScheduledAtAsc("UPCOMING");

            if (!upcomingMatches.isEmpty()) {

                Match nextMatch = upcomingMatches.get(0);

                if (nextMatch.getSeries() == null) {
                    return;
                }

                matchActivationService.startNextMatch(
                        nextMatch.getSeries().getId()
                );

                log.info("Next match started automatically");

                return;
            }

            // All matches completed: create a fresh series
            if (lastCompletedMatch != null &&
                    lastCompletedMatch.getSeries() != null) {

                String newSeriesId =
                        seriesRepetitionService.createNextSeries(
                                lastCompletedMatch.getSeries().getId()
                        );

                matchActivationService.startNextMatch(newSeriesId);

                log.info(
                        "New series started automatically: {}",
                        newSeriesId
                );
            }

        } catch (Exception exception) {

            log.warn(
                    "Automatic match activation failed",
                    exception
            );
        }
    }
}