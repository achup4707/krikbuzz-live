
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.MatchFixture;
import com.krikbuzz.backend.entity.Innings;
import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.entity.Player;
import com.krikbuzz.backend.entity.Series;
import com.krikbuzz.backend.entity.Team;
import com.krikbuzz.backend.repository.InningsRepository;
import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.SeriesRepository;
import com.krikbuzz.backend.repository.TeamRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class MatchSchedulingService {

    private final MatchRepository matchRepository;
    private final InningsRepository inningsRepository;
    private final TeamRepository teamRepository;
    private final SeriesRepository seriesRepository;

    private static final Set<String> VALID_STATUSES =
            Set.of(
                    "ALL",
                    "UPCOMING",
                    "LIVE",
                    "COMPLETED"
            );

    public MatchSchedulingService(
            MatchRepository matchRepository,
            InningsRepository inningsRepository,
            TeamRepository teamRepository,
            SeriesRepository seriesRepository
    ) {

        this.matchRepository = matchRepository;
        this.inningsRepository = inningsRepository;
        this.teamRepository = teamRepository;
        this.seriesRepository = seriesRepository;
    }

    // ==========================================
    // ALL MATCH FIXTURES
    // ==========================================

    public List<MatchFixture> getAllFixtures() {

        return matchRepository
                .findAllByOrderByScheduledAtAsc()
                .stream()
                .map(this::buildFixture)
                .toList();
    }

    // ==========================================
    // FILTER MATCHES BY STATUS
    // ==========================================

    public List<MatchFixture> getFixturesByStatus(
            String status
    ) {

        String normalizedStatus =
                normalizeStatus(status);

        if ("ALL".equals(normalizedStatus)) {
            return getAllFixtures();
        }

        return matchRepository
                .findByStatusOrderByScheduledAtAsc(
                        normalizedStatus
                )
                .stream()
                .map(this::buildFixture)
                .toList();
    }

    // ==========================================
    // SERIES MATCH FIXTURES
    // ==========================================

    public List<MatchFixture> getSeriesFixtures(
            String seriesId
    ) {

        validateSeries(seriesId);

        return matchRepository
                .findBySeries_IdOrderByMatchNumberAsc(
                        seriesId
                )
                .stream()
                .map(this::buildFixture)
                .toList();
    }

    // ==========================================
    // FILTER SERIES MATCHES
    // ==========================================

    public List<MatchFixture> getSeriesFixturesByStatus(
            String seriesId,
            String status
    ) {

        validateSeries(seriesId);

        String normalizedStatus =
                normalizeStatus(status);

        if ("ALL".equals(normalizedStatus)) {

            return getSeriesFixtures(seriesId);
        }

        return matchRepository
                .findBySeries_IdAndStatusOrderByMatchNumberAsc(
                        seriesId,
                        normalizedStatus
                )
                .stream()
                .map(this::buildFixture)
                .toList();
    }

    // ==========================================
    // INDIVIDUAL MATCH FIXTURE
    // ==========================================

    public MatchFixture getFixtureById(
            String matchId
    ) {

        Match match = matchRepository
                .findById(matchId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Match not found"
                        )
                );

        return buildFixture(match);
    }

    // ==========================================
    // CURRENT LIVE MATCH
    // ==========================================

    public MatchFixture getLiveMatch(
            String seriesId
    ) {

        validateSeries(seriesId);

        return matchRepository
                .findFirstBySeries_IdAndStatusOrderByMatchNumberAsc(
                        seriesId,
                        "LIVE"
                )
                .map(this::buildFixture)
                .orElse(null);
    }

    // ==========================================
    // NEXT UPCOMING MATCH
    // ==========================================

    public MatchFixture getNextMatch(
            String seriesId
    ) {

        validateSeries(seriesId);

        return matchRepository
                .findFirstBySeries_IdAndStatusOrderByMatchNumberAsc(
                        seriesId,
                        "UPCOMING"
                )
                .map(this::buildFixture)
                .orElse(null);
    }

    // ==========================================
    // BUILD MATCH FIXTURE RESPONSE
    // ==========================================

    private MatchFixture buildFixture(
            Match match
    ) {

        Team team1 = teamRepository
                .findByName(match.getTeam1())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Team not found: "
                                        + match.getTeam1()
                        )
                );

        Team team2 = teamRepository
                .findByName(match.getTeam2())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Team not found: "
                                        + match.getTeam2()
                        )
                );

        Series series = match.getSeries();

        List<Innings> inningsList =
                inningsRepository
                        .findByMatch_IdOrderByInningsNumberAsc(
                                match.getId()
                        );

        Innings team1Innings = null;
        Innings team2Innings = null;

        // Identify each team's batting innings
        for (Innings innings : inningsList) {

            String battingTeamId =
                    innings.getBattingTeam().getId();

            if (team1.getId().equals(battingTeamId)) {

                team1Innings = innings;

            } else if (
                    team2.getId().equals(battingTeamId)
            ) {

                team2Innings = innings;
            }
        }

        Player playerOfMatch =
                match.getPlayerOfMatch();

        return new MatchFixture(

                match.getId(),

                series == null
                        ? null
                        : series.getId(),

                series == null
                        ? null
                        : series.getName(),

                match.getMatchNumber(),

                series == null
                        ? "T20"
                        : series.getFormat(),

                team1.getId(),
                team1.getName(),
                team1.getShortName(),
                team1.getFlagCode(),

                team2.getId(),
                team2.getName(),
                team2.getShortName(),
                team2.getFlagCode(),

                match.getVenue(),

                match.getScheduledAt(),
                match.getStartedAt(),
                match.getCompletedAt(),

                match.getStatus(),

                team1Innings == null
                        ? null
                        : team1Innings.getRuns(),

                team1Innings == null
                        ? null
                        : team1Innings.getWickets(),

                team1Innings == null
                        ? null
                        : formatOvers(
                        team1Innings.getBalls()
                ),

                team2Innings == null
                        ? null
                        : team2Innings.getRuns(),

                team2Innings == null
                        ? null
                        : team2Innings.getWickets(),

                team2Innings == null
                        ? null
                        : formatOvers(
                        team2Innings.getBalls()
                ),

                match.getCurrentInnings(),
                match.getTotalOvers(),
                match.getTotalDeliveries(),
                match.getTarget(),

                match.getWinner(),
                match.getWinningMargin(),
                match.getResult(),

                playerOfMatch == null
                        ? null
                        : playerOfMatch.getId(),

                playerOfMatch == null
                        ? null
                        : playerOfMatch.getName(),

                playerOfMatch == null
                        ? null
                        : playerOfMatch.getImageUrl()
        );
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private String normalizeStatus(String status) {

        if (status == null || status.isBlank()) {
            return "ALL";
        }

        String normalized = status.trim()
                .toUpperCase(Locale.ROOT);

        if (!VALID_STATUSES.contains(normalized)) {

            throw new IllegalArgumentException(
                    "Invalid status. Allowed values: "
                            + "ALL, UPCOMING, LIVE, COMPLETED"
            );
        }

        return normalized;
    }

    private void validateSeries(String seriesId) {

        if (!seriesRepository.existsById(seriesId)) {

            throw new IllegalArgumentException(
                    "Series not found"
            );
        }
    }

    private String formatOvers(int balls) {

        return (balls / 6)
                + "."
                + (balls % 6);
    }
}
