package com.krikbuzz.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;

public class PredictionRequest {

    @NotBlank(message = "Match ID is required")
    private String matchId;

    @Positive(message = "Ball number must be positive")
    private int ballNumber;

    @NotBlank(message = "Prediction is required")
    @Pattern(
            regexp = "DOT|ONE|TWO|THREE|FOUR|SIX|WICKET",
            message = "Invalid prediction outcome"
    )
    private String predictedOutcome;

    public String getMatchId() {
        return matchId;
    }

    public void setMatchId(String matchId) {
        this.matchId = matchId;
    }

    public int getBallNumber() {
        return ballNumber;
    }

    public void setBallNumber(int ballNumber) {
        this.ballNumber = ballNumber;
    }

    public String getPredictedOutcome() {
        return predictedOutcome;
    }

    public void setPredictedOutcome(String predictedOutcome) {
        this.predictedOutcome = predictedOutcome;
    }
}