
package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.MatchAnalysis;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchAnalysisRepository
        extends JpaRepository<MatchAnalysis, Long> {

    // Retrieve all analysis for a match
    List<MatchAnalysis>
    findByMatchIdOrderByBallNumberDescCreatedAtDesc(
            String matchId
    );

    // Retrieve the latest analysis
    Optional<MatchAnalysis>
    findFirstByMatchIdOrderByBallNumberDescCreatedAtDesc(
            String matchId
    );

    // Retrieve analysis by type
    List<MatchAnalysis>
    findByMatchIdAndAnalysisTypeOrderByBallNumberDesc(
            String matchId,
            String analysisType
    );

    // Retrieve the latest analysis of a specific type
    Optional<MatchAnalysis>
    findFirstByMatchIdAndAnalysisTypeOrderByBallNumberDesc(
            String matchId,
            String analysisType
    );

    // Retrieve analysis for a particular innings
    List<MatchAnalysis>
    findByMatchIdAndInningsNumberOrderByBallNumberDesc(
            String matchId,
            int inningsNumber
    );

    // Retrieve the latest five analysis records
    List<MatchAnalysis>
    findTop5ByMatchIdOrderByBallNumberDescCreatedAtDesc(
            String matchId
    );

    // Prevent duplicate analysis generation
    boolean existsByMatchIdAndAnalysisTypeAndBallNumber(
            String matchId,
            String analysisType,
            int ballNumber
    );

    // Count analysis records
    long countByMatchId(String matchId);

    // Remove analysis if a match is explicitly reset
    void deleteByMatchId(String matchId);
}
