
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.SeriesStandings;
import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.entity.Series;
import com.krikbuzz.backend.entity.Team;
import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.SeriesRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class SeriesManagementService {

    private final SeriesRepository seriesRepository;
    private final MatchRepository matchRepository;

    public SeriesManagementService(
            SeriesRepository seriesRepository,
            MatchRepository matchRepository
    ) {
        this.seriesRepository = seriesRepository;
        this.matchRepository = matchRepository;
    }

    // Retrieve all series
    @Transactional(readOnly = true)
    public List<Series> getAllSeries() {

        return seriesRepository
                .findAllByOrderByStartDateDesc();
    }

    // Retrieve a particular series
    @Transactional(readOnly = true)
    public Series getSeriesById(String seriesId) {

        return seriesRepository.findById(seriesId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Series not found"
                        )
                );
    }

    // Retrieve all matches belonging to a series
    @Transactional(readOnly = true)
    public List<Match> getSeriesMatches(String seriesId) {

        getSeriesById(seriesId);

        return matchRepository
                .findBySeries_IdOrderByMatchNumberAsc(
                        seriesId
                );
    }

    // Update the overall series status and result
    @Transactional
    public Series updateSeriesStatus(String seriesId) {

        Series series = getSeriesById(seriesId);

        List<Match> matches =
                getSeriesMatches(seriesId);

        Team team1 = series.getTeam1();
        Team team2 = series.getTeam2();

        int team1Wins = countWins(matches, team1);
        int team2Wins = countWins(matches, team2);

        int completed = countCompleted(matches);

        int remaining = Math.max(
                0,
                series.getTotalMatches() - completed
        );

        boolean hasLiveMatch = matches.stream()
                .anyMatch(match ->
                        "LIVE".equals(match.getStatus())
                );

        series.setWinner(null);

        // All scheduled matches have been completed
        if (completed >= series.getTotalMatches()) {

            series.setStatus("COMPLETED");

            if (team1Wins > team2Wins) {

                series.setWinner(team1);

                series.setResult(
                        team1.getName()
                                + " won the series "
                                + team1Wins
                                + "-"
                                + team2Wins
                );

            } else if (team2Wins > team1Wins) {

                series.setWinner(team2);

                series.setResult(
                        team2.getName()
                                + " won the series "
                                + team2Wins
                                + "-"
                                + team1Wins
                );

            } else {

                series.setResult(
                        "Series drawn "
                                + team1Wins
                                + "-"
                                + team2Wins
                );
            }

        } else if (completed > 0 || hasLiveMatch) {

            series.setStatus("LIVE");

            // Check whether either team has
            // already secured the series
            if (team1Wins > team2Wins + remaining) {

                series.setWinner(team1);

                series.setResult(
                        team1.getName()
                                + " has secured the series "
                                + team1Wins
                                + "-"
                                + team2Wins
                );

            } else if (
                    team2Wins > team1Wins + remaining
            ) {

                series.setWinner(team2);

                series.setResult(
                        team2.getName()
                                + " has secured the series "
                                + team2Wins
                                + "-"
                                + team1Wins
                );

            } else if (team1Wins > team2Wins) {

                series.setResult(
                        team1.getName()
                                + " leads the series "
                                + team1Wins
                                + "-"
                                + team2Wins
                );

            } else if (team2Wins > team1Wins) {

                series.setResult(
                        team2.getName()
                                + " leads the series "
                                + team2Wins
                                + "-"
                                + team1Wins
                );

            } else {

                series.setResult(
                        "Series level "
                                + team1Wins
                                + "-"
                                + team2Wins
                );
            }

        } else {

            series.setStatus("UPCOMING");

            series.setResult(
                    "Series has not started"
            );
        }

        return seriesRepository.save(series);
    }

    // Calculate standings for both teams
    @Transactional(readOnly = true)
    public List<SeriesStandings> getSeriesStandings(
            String seriesId
    ) {

        Series series = getSeriesById(seriesId);

        List<Match> matches =
                getSeriesMatches(seriesId);

        Team team1 = series.getTeam1();
        Team team2 = series.getTeam2();

        int team1Wins = countWins(matches, team1);
        int team2Wins = countWins(matches, team2);

        int completed = countCompleted(matches);
        int tied = countTied(matches);

        int remaining = Math.max(
                0,
                series.getTotalMatches() - completed
        );

        boolean team1Winner =
                team1Wins > team2Wins + remaining;

        boolean team2Winner =
                team2Wins > team1Wins + remaining;

        List<SeriesStandings> standings =
                new ArrayList<>();

        standings.add(
                buildStanding(
                        team1,
                        completed,
                        team1Wins,
                        team2Wins,
                        tied,
                        remaining,
                        team1Wins > team2Wins,
                        team1Winner
                )
        );

        standings.add(
                buildStanding(
                        team2,
                        completed,
                        team2Wins,
                        team1Wins,
                        tied,
                        remaining,
                        team2Wins > team1Wins,
                        team2Winner
                )
        );

        // Sort by points, wins and team name
        standings.sort(
                Comparator.comparingInt(
                                SeriesStandings::points
                        ).reversed()
                        .thenComparing(
                                Comparator.comparingInt(
                                        SeriesStandings::matchesWon
                                ).reversed()
                        )
                        .thenComparing(
                                SeriesStandings::teamName
                        )
        );

        List<SeriesStandings> ranked =
                new ArrayList<>();

        int rank = 1;

        for (int i = 0; i < standings.size(); i++) {

            SeriesStandings standing =
                    standings.get(i);

            if (i > 0) {

                SeriesStandings previous =
                        standings.get(i - 1);

                if (standing.points() != previous.points()
                        || standing.matchesWon()
                        != previous.matchesWon()) {

                    rank = i + 1;
                }
            }

            ranked.add(
                    new SeriesStandings(
                            rank,
                            standing.teamId(),
                            standing.teamName(),
                            standing.teamShortName(),
                            standing.flagCode(),
                            standing.matchesPlayed(),
                            standing.matchesWon(),
                            standing.matchesLost(),
                            standing.matchesTied(),
                            standing.matchesRemaining(),
                            standing.points(),
                            standing.winPercentage(),
                            standing.seriesLeader(),
                            standing.seriesWinner()
                    )
            );
        }

        return ranked;
    }

    // Build an individual team's standings record
    private SeriesStandings buildStanding(
            Team team,
            int played,
            int won,
            int lost,
            int tied,
            int remaining,
            boolean leader,
            boolean winner
    ) {

        int points = (won * 2) + tied;

        double winPercentage = played == 0
                ? 0.0
                : Math.round(
                (won * 100.0 / played) * 100
        ) / 100.0;

        return new SeriesStandings(
                0,
                team.getId(),
                team.getName(),
                team.getShortName(),
                team.getFlagCode(),
                played,
                won,
                lost,
                tied,
                remaining,
                points,
                winPercentage,
                leader,
                winner
        );
    }

    // Count completed matches
    public int countCompleted(List<Match> matches) {

        return (int) matches.stream()
                .filter(match ->
                        "COMPLETED".equals(
                                match.getStatus()
                        )
                )
                .count();
    }

    // Count matches won by a particular team
    public int countWins(
            List<Match> matches,
            Team team
    ) {

        return (int) matches.stream()
                .filter(match ->
                        "COMPLETED".equals(
                                match.getStatus()
                        )
                )
                .filter(match ->
                        team.getName().equals(
                                match.getWinner()
                        )
                )
                .count();
    }

    // Count tied matches
    public int countTied(List<Match> matches) {

        return (int) matches.stream()
                .filter(match ->
                        "COMPLETED".equals(
                                match.getStatus()
                        )
                )
                .filter(match ->
                        "Match tied".equalsIgnoreCase(
                                match.getResult()
                        )
                )
                .count();
    }
}
