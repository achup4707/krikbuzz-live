package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.entity.Series;
import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.SeriesRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
public class SeriesRepetitionService {

    private final SeriesRepository seriesRepository;
    private final MatchRepository matchRepository;

    public SeriesRepetitionService(
            SeriesRepository seriesRepository,
            MatchRepository matchRepository) {

        this.seriesRepository = seriesRepository;
        this.matchRepository = matchRepository;
    }

    @Transactional
    public synchronized String createNextSeries(
            String previousSeriesId) {

        Series previousSeries = seriesRepository
                .findById(previousSeriesId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Previous series not found"));

        if (!"COMPLETED".equals(previousSeries.getStatus())) {
            throw new IllegalStateException(
                    "Previous series is not completed");
        }

        if (!matchRepository.findByStatus("LIVE").isEmpty()
                || !matchRepository.findByStatus("UPCOMING").isEmpty()) {

            throw new IllegalStateException(
                    "Another series is already active");
        }

        List<Match> previousMatches = matchRepository
                .findBySeries_IdOrderByMatchNumberAsc(
                        previousSeriesId);

        if (previousMatches.size() != 5 ||
                previousMatches.stream().anyMatch(
                        match -> !"COMPLETED".equals(match.getStatus()))) {

            throw new IllegalStateException(
                    "Previous series must contain five completed matches");
        }

        String cycleId = UUID.randomUUID().toString();

        String newSeriesId = "ind-aus-" + cycleId;

        LocalDate today = LocalDate.now(
                ZoneId.of("Asia/Kolkata"));

        Series newSeries = new Series();

        newSeries.setId(newSeriesId);
        newSeries.setName("India vs Australia T20 Series");
        newSeries.setTeam1(previousSeries.getTeam1());
        newSeries.setTeam2(previousSeries.getTeam2());
        newSeries.setFormat("T20");
        newSeries.setTotalMatches(5);
        newSeries.setStartDate(today);
        newSeries.setEndDate(today);
        newSeries.setStatus("UPCOMING");
        newSeries.setResult("Series has not started");

        seriesRepository.save(newSeries);

        Instant now = Instant.now();

        for (Match previousMatch : previousMatches) {

            int matchNumber = previousMatch.getMatchNumber();

            Match match = new Match();

            match.setId("demo-" + cycleId + "-" + matchNumber);

            match.setSeries(newSeries);
            match.setMatchNumber(matchNumber);
            match.setVenue(previousMatch.getVenue());

            match.setTeam1(previousMatch.getTeam1());
            match.setTeam2(previousMatch.getTeam2());
            match.setBattingTeam(previousMatch.getTeam1());

            match.setStatus("UPCOMING");

            match.setRuns(0);
            match.setWickets(0);
            match.setBalls(0);
            match.setTotalOvers(20);

            match.setCurrentInnings(1);
            match.setTotalDeliveries(0);
            match.setTarget(0);

            match.setScheduledAt(
                    now.plusSeconds((matchNumber - 1) * 780L));

            matchRepository.save(match);
        }

        return newSeriesId;
    }
}