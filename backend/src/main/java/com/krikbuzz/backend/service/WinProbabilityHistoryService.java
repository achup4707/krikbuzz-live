
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.WinProbabilityResponse;
import com.krikbuzz.backend.dto.WinProbabilityPoint;
import com.krikbuzz.backend.dto.WinProbabilityHistory;

import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.entity.BallEvent;

import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.repository.BallEventRepository;

import com.krikbuzz.backend.util.CricketRules;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class WinProbabilityHistoryService {

    private static final String MODEL = "HEURISTIC_V1";

    private final MatchRepository matchRepository;

    private final BallEventRepository ballEventRepository;

    private final WinProbabilityService winProbabilityService;

    public WinProbabilityHistoryService(
            MatchRepository matchRepository,
            BallEventRepository ballEventRepository,
            WinProbabilityService winProbabilityService
    ) {

        this.matchRepository = matchRepository;
        this.ballEventRepository = ballEventRepository;
        this.winProbabilityService = winProbabilityService;
    }

    // ==========================================
    // CURRENT WIN PROBABILITY
    // ==========================================

    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public WinProbabilityResponse getCurrentProbability(
            String matchId
    ) {

        Match match = findMatch(matchId);

        WinProbabilityService.WinProbability probability =
                winProbabilityService.calculate(match);

        String favoredTeam = "EVEN";

        if (probability.team1WinProbability()
                > probability.team2WinProbability()) {

            favoredTeam = match.getTeam1();

        } else if (probability.team2WinProbability()
                > probability.team1WinProbability()) {

            favoredTeam = match.getTeam2();
        }

        Instant timestamp = ballEventRepository
                .findFirstByMatchIdOrderByBallNumberDesc(matchId)
                .map(BallEvent::getTimestamp)
                .orElse(Instant.now());

        return new WinProbabilityResponse(

                match.getId(),
                match.getStatus(),

                match.getTeam1(),
                match.getTeam2(),

                probability.team1WinProbability(),
                probability.team2WinProbability(),

                match.getBattingTeam(),

                match.getCurrentInnings(),
                match.getTotalDeliveries(),

                match.getRuns(),
                match.getWickets(),

                match.getOvers(),

                match.getTarget(),
                match.getRunsRequired(),
                match.getBallsRemaining(),

                match.getCurrentRunRate(),
                match.getRequiredRunRate(),

                favoredTeam,
                MODEL,

                timestamp
        );
    }

    // ==========================================
    // HISTORICAL WIN PROBABILITY
    // ==========================================

    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public WinProbabilityHistory getProbabilityHistory(
            String matchId
    ) {

        Match match = findMatch(matchId);

        List<BallEvent> deliveries = ballEventRepository
                .findByMatchIdOrderByBallNumberAsc(matchId);

        List<WinProbabilityPoint> history = new ArrayList<>();

        for (BallEvent delivery : deliveries) {

            WinProbabilityService.WinProbability probability =
                    getDeliveryProbability(match, delivery);

            history.add(new WinProbabilityPoint(

                    delivery.getBallNumber(),

                    delivery.getInningsNumber(),

                    delivery.getInningsBallNumber(),

                    delivery.getOverNumber(),

                    delivery.getTotalRuns(),

                    delivery.getTotalWickets(),

                    delivery.getOutcome(),

                    delivery.getBatter() != null
                            ? delivery.getBatter().getName()
                            : null,

                    delivery.getBowler() != null
                            ? delivery.getBowler().getName()
                            : null,

                    probability.team1WinProbability(),

                    probability.team2WinProbability(),

                    delivery.getTimestamp()
            ));
        }

        WinProbabilityService.WinProbability current =
                winProbabilityService.calculate(match);

        return new WinProbabilityHistory(

                match.getId(),

                match.getTeam1(),
                match.getTeam2(),

                match.getStatus(),

                match.getTotalDeliveries(),

                history.size(),

                current.team1WinProbability(),
                current.team2WinProbability(),

                MODEL,

                history
        );
    }

    // ==========================================
    // DELIVERY PROBABILITY RECONSTRUCTION
    // ==========================================

    private WinProbabilityService.WinProbability
    getDeliveryProbability(
            Match match,
            BallEvent delivery
    ) {

        // Final delivery reflects actual match result
        if (CricketRules.COMPLETED.equals(match.getStatus())
                && delivery.getBallNumber()
                == match.getTotalDeliveries()) {

            return winProbabilityService.calculate(match);
        }

        // Use stored probabilities when available
        if (delivery.getTeam1WinProbability() != null
                && delivery.getTeam2WinProbability() != null) {

            return new WinProbabilityService.WinProbability(

                    delivery.getTeam1WinProbability(),
                    delivery.getTeam2WinProbability()
            );
        }

        // Create temporary historical match snapshot
        Match snapshot = new Match();

        snapshot.setId(match.getId());

        snapshot.setTeam1(match.getTeam1());
        snapshot.setTeam2(match.getTeam2());

        snapshot.setStatus(CricketRules.LIVE);

        snapshot.setCurrentInnings(
                delivery.getInningsNumber()
        );

        snapshot.setTotalDeliveries(
                delivery.getBallNumber()
        );

        snapshot.setTotalOvers(
                match.getTotalOvers()
        );

        snapshot.setRuns(
                delivery.getTotalRuns()
        );

        snapshot.setWickets(
                delivery.getTotalWickets()
        );

        snapshot.setBalls(
                delivery.getInningsBallNumber()
        );

        // ======================================
        // FIRST INNINGS
        // ======================================

        if (delivery.getInningsNumber() == 1) {

            snapshot.setBattingTeam(match.getTeam1());
            snapshot.setTarget(0);

            boolean firstInningsCompleted =
                    delivery.getInningsBallNumber()
                            >= match.getTotalOvers()
                            * CricketRules.BALLS_PER_OVER

                            || delivery.getTotalWickets()
                            >= CricketRules.MAX_WICKETS;

            // Reconstruct the beginning of the chase
            // on the final ball of the first innings
            if (firstInningsCompleted) {

                snapshot.setCurrentInnings(2);

                snapshot.setBattingTeam(
                        match.getTeam2()
                );

                snapshot.setTarget(
                        delivery.getTotalRuns() + 1
                );

                snapshot.setRuns(0);
                snapshot.setWickets(0);
                snapshot.setBalls(0);
            }

        } else {

            // ==================================
            // SECOND INNINGS
            // ==================================

            snapshot.setBattingTeam(match.getTeam2());

            snapshot.setTarget(
                    delivery.getTarget() > 0
                            ? delivery.getTarget()
                            : match.getTarget()
            );
        }

        return winProbabilityService.calculate(snapshot);
    }

    // ==========================================
    // FIND MATCH
    // ==========================================

    private Match findMatch(String matchId) {

        return matchRepository.findById(matchId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Match not found: " + matchId
                        )
                );
    }
}
