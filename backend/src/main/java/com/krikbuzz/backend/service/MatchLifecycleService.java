package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.*;
import com.krikbuzz.backend.repository.*;
import com.krikbuzz.backend.util.CricketRules;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class MatchLifecycleService {

    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;
    private final InningsRepository inningsRepository;
    private final InningsService inningsService;

    public MatchLifecycleService(
            MatchRepository matchRepository,
            TeamRepository teamRepository,
            InningsRepository inningsRepository,
            InningsService inningsService) {

        this.matchRepository = matchRepository;
        this.teamRepository = teamRepository;
        this.inningsRepository = inningsRepository;
        this.inningsService = inningsService;
    }

    // Start a new match
    @Transactional
    public Match startMatch(String matchId) {

        Match match = matchRepository
                .findByIdForUpdate(matchId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Match not found: " + matchId
                        ));

        if (!CricketRules.UPCOMING.equals(
                match.getStatus())) {

            throw new IllegalStateException(
                    "Only upcoming matches can be started"
            );
        }

        Team battingTeam = findTeam(match.getTeam1());
        Team bowlingTeam = findTeam(match.getTeam2());

        match.setStatus(CricketRules.LIVE);
        match.setStartedAt(Instant.now());
        match.setCompletedAt(null);

        match.setCurrentInnings(
                CricketRules.FIRST_INNINGS
        );

        match.setTotalDeliveries(0);
        match.setTarget(0);
        match.setWinner(null);
        match.setResult(null);
        match.setWinningMargin(null);
        match.setPlayerOfMatch(null);

        Innings firstInnings =
                inningsService.initializeInnings(
                        match,
                        CricketRules.FIRST_INNINGS,
                        battingTeam,
                        bowlingTeam,
                        0
                );

        synchronizeMatchScore(match, firstInnings);

        return matchRepository.save(match);
    }

    // Check whether an innings has finished
    public boolean isInningsFinished(Innings innings) {

        boolean limitReached =
                CricketRules.isInningsComplete(
                        innings.getBalls(),
                        innings.getWickets(),
                        innings.getTotalOvers()
                );

        boolean targetAchieved =
                innings.getInningsNumber()
                        == CricketRules.SECOND_INNINGS

                        && CricketRules.isTargetAchieved(
                        innings.getRuns(),
                        innings.getTarget()
                );

        return limitReached || targetAchieved;
    }

    // Process the end of an innings
    @Transactional
    public void finishInnings(
            Match match, Innings innings) {

        if (!CricketRules.LIVE.equals(
                match.getStatus())) {

            throw new IllegalStateException(
                    "Match is not live"
            );
        }

        if (innings.getInningsNumber()
                != match.getCurrentInnings()) {

            throw new IllegalStateException(
                    "Innings is not the current innings"
            );
        }

        if (!CricketRules.LIVE.equals(
                innings.getStatus())) {

            throw new IllegalStateException(
                    "Innings is not live"
            );
        }

        if (!isInningsFinished(innings)) {

            throw new IllegalStateException(
                    "Innings has not finished"
            );
        }

        innings.setStatus(CricketRules.COMPLETED);

        inningsRepository.save(innings);

        if (innings.getInningsNumber()
                == CricketRules.FIRST_INNINGS) {

            startSecondInnings(match, innings);

        } else {

            completeMatch(match, innings);
        }

        matchRepository.save(match);
    }

    // Start the second innings
    private void startSecondInnings(
            Match match, Innings firstInnings) {

        int target = firstInnings.getRuns() + 1;

        match.setCurrentInnings(
                CricketRules.SECOND_INNINGS
        );

        match.setTarget(target);

        Innings secondInnings =
                inningsService.initializeInnings(
                        match,
                        CricketRules.SECOND_INNINGS,
                        firstInnings.getBowlingTeam(),
                        firstInnings.getBattingTeam(),
                        target
                );

        synchronizeMatchScore(
                match, secondInnings
        );
    }

    // Calculate the final match result
    private void completeMatch(
            Match match, Innings secondInnings) {

        Innings firstInnings =
                inningsRepository
                        .findByMatch_IdAndInningsNumber(
                                match.getId(),
                                CricketRules.FIRST_INNINGS
                        )
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "First innings not found"
                                ));

        int firstScore = firstInnings.getRuns();
        int secondScore = secondInnings.getRuns();

        String firstTeam =
                firstInnings.getBattingTeam().getName();

        String secondTeam =
                secondInnings.getBattingTeam().getName();

        if (secondScore > firstScore) {

            int wicketsRemaining =
                    CricketRules.MAX_WICKETS
                            - secondInnings.getWickets();

            String margin = wicketsRemaining
                    + (wicketsRemaining == 1
                    ? " wicket" : " wickets");

            match.setWinner(secondTeam);
            match.setWinningMargin(margin);

            match.setResult(
                    secondTeam + " won by " + margin
            );

        } else if (firstScore > secondScore) {

            int runsDifference =
                    firstScore - secondScore;

            String margin = runsDifference
                    + (runsDifference == 1
                    ? " run" : " runs");

            match.setWinner(firstTeam);
            match.setWinningMargin(margin);

            match.setResult(
                    firstTeam + " won by " + margin
            );

        } else {

            match.setWinner(null);
            match.setWinningMargin(null);
            match.setResult("Match tied");
        }

        synchronizeMatchScore(
                match, secondInnings
        );

        match.setStatus(CricketRules.COMPLETED);
        match.setCompletedAt(Instant.now());
    }

    // Keep match score synchronized with current innings
    public void synchronizeMatchScore(
            Match match, Innings innings) {

        match.setBattingTeam(
                innings.getBattingTeam().getName()
        );

        match.setRuns(innings.getRuns());
        match.setWickets(innings.getWickets());
        match.setBalls(innings.getBalls());
        match.setTarget(innings.getTarget());

        match.setCurrentInnings(
                innings.getInningsNumber()
        );
    }

    private Team findTeam(String teamName) {

        return teamRepository
                .findByName(teamName)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Team not found: " + teamName
                        ));
    }
}