
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.*;
import com.krikbuzz.backend.entity.*;
import com.krikbuzz.backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class LiveMatchService{

    private final MatchRepository matchRepository;
    private final InningsRepository inningsRepository;
    private final BattingStatsRepository battingStatsRepository;
    private final BowlingStatsRepository bowlingStatsRepository;
    private final BallEventRepository ballEventRepository;

    public LiveMatchService(
            MatchRepository matchRepository,
            InningsRepository inningsRepository,
            BattingStatsRepository battingStatsRepository,
            BowlingStatsRepository bowlingStatsRepository,
            BallEventRepository ballEventRepository) {

        this.matchRepository = matchRepository;
        this.inningsRepository = inningsRepository;
        this.battingStatsRepository = battingStatsRepository;
        this.bowlingStatsRepository = bowlingStatsRepository;
        this.ballEventRepository = ballEventRepository;
    }

    // Build complete live match response
    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ,
            propagation = Propagation.REQUIRES_NEW
    )
    public LiveMatchResponse getLiveMatch(String matchId) {

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Match not found: " + matchId
                        )
                );

        Series series = match.getSeries();

        List<Innings> inningsList =
                inningsRepository
                        .findByMatch_IdOrderByInningsNumberAsc(matchId);

        Innings currentInnings = inningsList.stream()
                .filter(i -> i.getInningsNumber()
                        == match.getCurrentInnings())
                .findFirst()
                .orElse(null);

        boolean live = "LIVE".equals(match.getStatus());

        LiveTeamScore team1 = buildTeamScore(
                series.getTeam1(), inningsList, live
        );

        LiveTeamScore team2 = buildTeamScore(
                series.getTeam2(), inningsList, live
        );

        LiveBatter striker = null;
        LiveBatter nonStriker = null;
        LiveBowler currentBowler = null;

        if (live && currentInnings != null) {

            striker = buildBatter(
                    currentInnings,
                    currentInnings.getStriker(),
                    true
            );

            nonStriker = buildBatter(
                    currentInnings,
                    currentInnings.getNonStriker(),
                    false
            );

            currentBowler = buildBowler(
                    currentInnings,
                    currentInnings.getCurrentBowler()
            );
        }

        List<RecentDelivery> recentDeliveries =
                getRecentDeliveries(match);

        Player playerOfMatch = match.getPlayerOfMatch();

        return new LiveMatchResponse(

                match.getId(),
                series.getId(),
                series.getName(),
                match.getMatchNumber(),
                series.getFormat(),
                match.getVenue(),

                match.getStatus(),
                match.getScheduledAt(),
                match.getStartedAt(),
                match.getCompletedAt(),

                team1,
                team2,

                match.getBattingTeam(),
                match.getCurrentInnings(),
                match.getTotalOvers(),
                match.getTotalDeliveries(),

                match.getRuns(),
                match.getWickets(),
                match.getBalls(),
                match.getOvers(),

                match.getTarget(),
                match.getRunsRequired(),
                match.getBallsRemaining(),
                match.getCurrentRunRate(),
                match.getRequiredRunRate(),

                striker,
                nonStriker,
                currentBowler,

                recentDeliveries,

                match.getWinner(),
                match.getResult(),
                match.getWinningMargin(),

                playerId(playerOfMatch),
                playerName(playerOfMatch),

                playerOfMatch == null
                        ? null
                        : playerOfMatch.getImageUrl()
        );
    }

    // Build individual team scores
    private LiveTeamScore buildTeamScore(
            Team team,
            List<Innings> inningsList,
            boolean live) {

        Innings innings = inningsList.stream()
                .filter(i -> i.getBattingTeam()
                        .getId().equals(team.getId()))
                .findFirst()
                .orElse(null);

        if (innings == null) {

            return new LiveTeamScore(

                    team.getId(),
                    team.getName(),
                    team.getShortName(),
                    team.getFlagCode(),
                    team.getPrimaryColor(),
                    team.getSecondaryColor(),

                    null,
                    null,
                    null,
                    null,
                    null,
                    null,

                    false,
                    "YET_TO_BAT"
            );
        }

        double runRate = innings.getBalls() == 0
                ? 0.0
                : innings.getRuns() * 6.0 / innings.getBalls();

        runRate = Math.round(runRate * 100.0) / 100.0;

        return new LiveTeamScore(

                team.getId(),
                team.getName(),
                team.getShortName(),
                team.getFlagCode(),
                team.getPrimaryColor(),
                team.getSecondaryColor(),

                innings.getInningsNumber(),
                innings.getRuns(),
                innings.getWickets(),
                innings.getBalls(),
                formatOvers(innings.getBalls()),
                runRate,

                live && "LIVE".equals(innings.getStatus()),
                innings.getStatus()
        );
    }

    // Build current batter statistics
    private LiveBatter buildBatter(
            Innings innings,
            Player player,
            boolean striker) {

        if (player == null) {
            return null;
        }

        BattingStats stats = battingStatsRepository
                .findByInnings_IdAndPlayer_Id(
                        innings.getId(),
                        player.getId()
                )
                .orElse(null);

        return new LiveBatter(

                player.getId(),
                player.getName(),
                player.getImageUrl(),
                player.getTeam().getId(),
                player.getJerseyNumber(),

                stats == null ? 0 : stats.getRuns(),
                stats == null ? 0 : stats.getBalls(),
                stats == null ? 0 : stats.getFours(),
                stats == null ? 0 : stats.getSixes(),
                stats == null ? 0.0 : stats.getStrikeRate(),

                striker,
                player.isCaptain(),
                player.isWicketKeeper()
        );
    }

    // Build current bowler statistics
    private LiveBowler buildBowler(
            Innings innings,
            Player player) {

        if (player == null) {
            return null;
        }

        BowlingStats stats = bowlingStatsRepository
                .findByInnings_IdAndPlayer_Id(
                        innings.getId(),
                        player.getId()
                )
                .orElse(null);

        return new LiveBowler(

                player.getId(),
                player.getName(),
                player.getImageUrl(),
                player.getTeam().getId(),
                player.getJerseyNumber(),

                stats == null ? "0.0" : stats.getOvers(),
                stats == null ? 0 : stats.getBalls(),
                stats == null ? 0 : stats.getMaidens(),
                stats == null ? 0 : stats.getRuns(),
                stats == null ? 0 : stats.getWickets(),
                stats == null ? 0 : stats.getDotBalls(),
                stats == null ? 0 : stats.getFours(),
                stats == null ? 0 : stats.getSixes(),
                stats == null ? 0.0 : stats.getEconomy(),

                true,
                player.isCaptain()
        );
    }

    // Retrieve latest six deliveries
    private List<RecentDelivery> getRecentDeliveries(
            Match match) {

        List<BallEvent> events = new ArrayList<>(
                ballEventRepository
                        .findTop6ByMatchIdAndInningsNumberOrderByInningsBallNumberDesc(
                                match.getId(),
                                match.getCurrentInnings()
                        )
        );

        Collections.reverse(events);

        return events.stream()
                .map(this::buildRecentDelivery)
                .toList();
    }

    // Convert ball event into delivery DTO
    private RecentDelivery buildRecentDelivery(
            BallEvent event) {

        return new RecentDelivery(

                event.getBallNumber(),
                event.getInningsNumber(),
                event.getInningsBallNumber(),
                event.getOverNumber(),

                playerId(event.getBatter()),
                playerName(event.getBatter()),
                playerId(event.getBowler()),
                playerName(event.getBowler()),

                event.getRuns(),
                event.isWicket(),
                event.getOutcome(),

                playerId(event.getDismissedPlayer()),
                playerName(event.getDismissedPlayer()),
                event.getDismissalType(),

                event.getTotalRuns(),
                event.getTotalWickets(),

                event.getCommentary(),
                event.getAiCommentary(),

                event.getTimestamp()
        );
    }

    private String formatOvers(int balls) {

        return (balls / 6) + "." + (balls % 6);
    }

    private String playerId(Player player) {

        return player == null ? null : player.getId();
    }

    private String playerName(Player player) {

        return player == null ? null : player.getName();
    }
}
