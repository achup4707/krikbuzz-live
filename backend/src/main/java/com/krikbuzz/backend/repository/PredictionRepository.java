package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PredictionRepository
        extends JpaRepository<Prediction, Long> {

    boolean existsByUserIdAndMatchIdAndBallNumber(
            Long userId, String matchId, int ballNumber);

    List<Prediction> findByMatchIdAndBallNumberAndStatus(
            String matchId, int ballNumber, String status);

    List<Prediction> findByUserIdOrderByCreatedAtDesc(
            Long userId);

    List<Prediction> findByMatchId(String matchId);

    void deleteByMatchId(String matchId);

    // Retrieve all evaluated predictions for leaderboard
    List<Prediction> findByStatusIn(List<String> statuses);
}