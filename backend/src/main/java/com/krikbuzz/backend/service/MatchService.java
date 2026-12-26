
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.repository.MatchRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MatchService {

    private final MatchRepository matchRepository;

    public MatchService(MatchRepository matchRepository) {
        this.matchRepository = matchRepository;
    }

    // Retrieve all matches
    public List<Match> getAllMatches() {
        return matchRepository.findAll();
    }

    // Retrieve a specific match
    public Optional<Match> getMatchById(String id) {
        return matchRepository.findById(id);
    }

    // Save or update a match
    public Match saveMatch(Match match) {
        return matchRepository.save(match);
    }

    // Create the demo match
    public Match createDemoMatch() {

        return matchRepository.findById("demo")
                .orElseGet(() -> {

                    Match match = new Match();

                    match.setId("demo");
                    match.setTeam1("India");
                    match.setTeam2("Australia");
                    match.setBattingTeam("India");
                    match.setStatus("LIVE");
                    match.setRuns(0);
                    match.setWickets(0);
                    match.setBalls(0);
                    match.setTotalOvers(20);

                    return matchRepository.save(match);
                });
    }
}
