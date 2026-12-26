package com.krikbuzz.backend.config;

import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.entity.Series;
import com.krikbuzz.backend.entity.Team;

import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.SeriesRepository;
import com.krikbuzz.backend.repository.TeamRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

@Component
@Order(2)
public class DemoMatchInitializer implements CommandLineRunner {

    private static final String SERIES_ID = "ind-aus-t20-2026";

    private final TeamRepository teamRepository;
    private final SeriesRepository seriesRepository;
    private final MatchRepository matchRepository;

    public DemoMatchInitializer(
            TeamRepository teamRepository,
            SeriesRepository seriesRepository,
            MatchRepository matchRepository) {

        this.teamRepository = teamRepository;
        this.seriesRepository = seriesRepository;
        this.matchRepository = matchRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {

        Team india = teamRepository.findById("IND")
                .orElseThrow(() ->
                        new IllegalStateException("India team not found"));

        Team australia = teamRepository.findById("AUS")
                .orElseThrow(() ->
                        new IllegalStateException("Australia team not found"));

        Series series = initializeSeries(india, australia);

        initializeMatch(
                "demo", series, 1,
                "Wankhede Stadium, Mumbai",
                LocalDate.of(2026, 12, 23)
        );

        initializeMatch(
                "demo-2", series, 2,
                "M. Chinnaswamy Stadium, Bengaluru",
                LocalDate.of(2026, 12, 25)
        );

        initializeMatch(
                "demo-3", series, 3,
                "M. A. Chidambaram Stadium, Chennai",
                LocalDate.of(2026, 12, 27)
        );

        initializeMatch(
                "demo-4", series, 4,
                "Eden Gardens, Kolkata",
                LocalDate.of(2026, 12, 29)
        );

        initializeMatch(
                "demo-5", series, 5,
                "Narendra Modi Stadium, Ahmedabad",
                LocalDate.of(2026, 12, 31)
        );

        System.out.println("==============================");
        System.out.println("DEMO SERIES INITIALIZED");
        System.out.println("Series: " + series.getName());

        System.out.println("Total matches: "
                + matchRepository
                .findBySeries_IdOrderByMatchNumberAsc(SERIES_ID)
                .size());

        System.out.println("==============================");
    }

    private Series initializeSeries(
            Team india, Team australia) {

        return seriesRepository.findById(SERIES_ID)
                .orElseGet(() -> {

                    Series series = new Series();

                    series.setId(SERIES_ID);
                    series.setName("India vs Australia T20 Series 2026");
                    series.setTeam1(india);
                    series.setTeam2(australia);
                    series.setFormat("T20");
                    series.setTotalMatches(5);
                    series.setStartDate(
                            LocalDate.of(2026, 12, 23));
                    series.setEndDate(
                            LocalDate.of(2026, 12, 31));
                    series.setStatus("UPCOMING");

                    return seriesRepository.save(series);
                });
    }

    private void initializeMatch(
            String matchId,
            Series series,
            int matchNumber,
            String venue,
            LocalDate date) {

        Match match = matchRepository.findById(matchId)
                .orElseGet(() -> {

                    Match newMatch = new Match();

                    newMatch.setId(matchId);
                    newMatch.setTeam1("India");
                    newMatch.setTeam2("Australia");
                    newMatch.setBattingTeam("India");

                    newMatch.setRuns(0);
                    newMatch.setWickets(0);
                    newMatch.setBalls(0);
                    newMatch.setTotalOvers(20);

                    newMatch.setCurrentInnings(1);
                    newMatch.setTotalDeliveries(0);
                    newMatch.setTarget(0);

                    newMatch.setStatus("UPCOMING");

                    return newMatch;
                });

        // Already initialized: preserve existing match progress

        if (match.getSeries() != null) {
            return;
        }

        match.setSeries(series);
        match.setMatchNumber(matchNumber);
        match.setVenue(venue);

        match.setScheduledAt(
                date.atTime(LocalTime.of(19, 0))
                        .atZone(ZoneId.of("Asia/Kolkata"))
                        .toInstant()
        );

        matchRepository.save(match);

        System.out.println(
                "MATCH INITIALIZED | "
                        + matchId
                        + " | Match " + matchNumber
                        + " | " + venue
        );
    }
}