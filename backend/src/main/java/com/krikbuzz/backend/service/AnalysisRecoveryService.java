
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.Match;

import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.MatchAnalysisRepository;
import com.krikbuzz.backend.repository.SeriesAnalysisRepository;

import org.springframework.scheduling.annotation.Scheduled;

import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AnalysisRecoveryService {

    private static final Logger log =
            LoggerFactory.getLogger(
                    AnalysisRecoveryService.class
            );

    private final MatchRepository matchRepository;
    private final MatchAnalysisRepository analysisRepository;
    private final SeriesAnalysisRepository seriesAnalysisRepository;

    private final PlayerOfMatchService playerOfMatchService;
    private final MatchAnalysisService matchAnalysisService;
    private final SeriesAnalysisService seriesAnalysisService;

    public AnalysisRecoveryService(

            MatchRepository matchRepository,

            MatchAnalysisRepository analysisRepository,

            SeriesAnalysisRepository seriesAnalysisRepository,

            PlayerOfMatchService playerOfMatchService,

            MatchAnalysisService matchAnalysisService,

            SeriesAnalysisService seriesAnalysisService
    ) {

        this.matchRepository = matchRepository;
        this.analysisRepository = analysisRepository;
        this.seriesAnalysisRepository =
                seriesAnalysisRepository;

        this.playerOfMatchService = playerOfMatchService;
        this.matchAnalysisService = matchAnalysisService;
        this.seriesAnalysisService = seriesAnalysisService;
    }

    // ==========================================
    // RECOVER MISSING COMPLETED-MATCH ANALYSIS
    // ==========================================

    @Scheduled(
            initialDelay = 20000,
            fixedDelay = 60000
    )
    public synchronized void recoverMissingAnalysis() {

        try {

            List<Match> completedMatches =
                    matchRepository.findByStatus(
                            "COMPLETED"
                    );

            Set<String> seriesIds = new HashSet<>();

            for (Match match : completedMatches) {

                try {

                    if (match.getSeries() != null) {

                        seriesIds.add(
                                match.getSeries().getId()
                        );
                    }

                    if (match.getPlayerOfMatch() == null) {

                        playerOfMatchService
                                .selectPlayerOfMatch(
                                        match.getId()
                                );
                    }

                    boolean summaryExists =
                            analysisRepository
                                    .existsByMatchIdAndAnalysisTypeAndBallNumber(

                                            match.getId(),

                                            "MATCH_SUMMARY",

                                            match.getTotalDeliveries()
                                    );

                    if (!summaryExists) {

                        matchAnalysisService
                                .generateAnalysis(

                                        match.getId(),

                                        "MATCH_SUMMARY"
                                );

                        log.info(
                                "Recovered match summary: {}",
                                match.getId()
                        );
                    }

                } catch (Exception exception) {

                    log.warn(
                            "Analysis recovery failed for {}: {}",
                            match.getId(),
                            exception.getMessage()
                    );
                }
            }

            // Recover the latest series analysis.

            for (String seriesId : seriesIds) {

                try {

                    long liveMatches =
                            matchRepository
                                    .countBySeries_IdAndStatus(
                                            seriesId,
                                            "LIVE"
                                    );

                    if (liveMatches > 0) {
                        continue;
                    }

                    int completedCount = Math.toIntExact(

                            matchRepository
                                    .countBySeries_IdAndStatus(
                                            seriesId,
                                            "COMPLETED"
                                    )
                    );

                    boolean exists =
                            seriesAnalysisRepository
                                    .existsBySeriesIdAndCompletedMatches(

                                            seriesId,

                                            completedCount
                                    );

                    if (!exists) {

                        seriesAnalysisService
                                .generateAnalysis(seriesId);

                        log.info(
                                "Recovered series analysis: {}",
                                seriesId
                        );
                    }

                } catch (Exception exception) {

                    log.warn(
                            "Series recovery failed for {}: {}",
                            seriesId,
                            exception.getMessage()
                    );
                }
            }

        } catch (Exception exception) {

            log.warn(
                    "Analysis recovery failed: {}",
                    exception.getMessage()
            );
        }
    }
}
