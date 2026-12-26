import { useState } from "react";
import { useAuth } from "../context/AuthContext";
import { submitPrediction } from "../services/api";

const OUTCOMES = [
    { value: "DOT", label: "Dot Ball", symbol: "0" },
    { value: "ONE", label: "1 Run", symbol: "1" },
    { value: "TWO", label: "2 Runs", symbol: "2" },
    { value: "THREE", label: "3 Runs", symbol: "3" },
    { value: "FOUR", label: "Four", symbol: "4" },
    { value: "SIX", label: "Six", symbol: "6" },
    { value: "WICKET", label: "Wicket", symbol: "W" }
];

export default function PredictionPanel({
                                            match,
                                            predictions = [],
                                            onPredictionSubmitted,
                                            onNavigate,
                                            connected = false
                                        }) {

    const {
        token,
        isAuthenticated,
        logout
    } = useAuth();

    const [selection, setSelection] = useState(null);

    const [submitting, setSubmitting] = useState(false);

    const [feedback, setFeedback] = useState(null);

    const nextBall = (match?.balls ?? 0) + 1;

    const isLive = match?.status === "LIVE";

    const matchId = match?.id;

    // Check whether the user has already predicted
    // the next delivery

    const existingPrediction = predictions.find(
        (prediction) =>
            prediction.matchId === matchId &&
            prediction.ballNumber === nextBall
    );

    const selectedOutcome =
        selection?.ballNumber === nextBall
            ? selection.outcome
            : "";

    const canPredict =
        isAuthenticated &&
        isLive &&
        connected &&
        !existingPrediction &&
        !submitting;

    // Calculate prediction statistics

    const correctPredictions = predictions.filter(
        (prediction) =>
            prediction.status === "CORRECT"
    ).length;

    const totalPoints = predictions.reduce(
        (total, prediction) =>
            total + (prediction.points || 0),
        0
    );

    // Submit prediction

    async function handleSubmit() {

        if (!canPredict || !selectedOutcome) {
            return;
        }

        const targetBall = nextBall;

        setSubmitting(true);
        setFeedback(null);

        try {

            const prediction = await submitPrediction(
                matchId,
                targetBall,
                selectedOutcome,
                token
            );

            setFeedback({
                type: "success",
                message:
                    `Prediction submitted for ball ${targetBall}!`
            });

            setSelection(null);

            onPredictionSubmitted?.(prediction);

        } catch (error) {

            if (error.status === 401) {

                logout();
                onNavigate("login");

                return;
            }

            setFeedback({
                type: "error",
                message:
                    error.message ||
                    "Unable to submit prediction."
            });

        } finally {

            setSubmitting(false);
        }
    }

    return (

        <section className="panel prediction-card">

            {/* Panel header */}

            <div className="panel-header">

                <div>

                    <h2>Predict the Next Ball</h2>

                    <p className="panel-subtitle">
                        Earn 10 points for every correct prediction
                    </p>

                </div>

                <span className="panel-icon">
                    🎯
                </span>

            </div>

            {/* Guest user */}

            {!isAuthenticated ? (

                <div className="empty-state">

                    <h3>Ready to test your cricket knowledge?</h3>

                    <p>
                        Log in to make predictions
                        and compete on the leaderboard.
                    </p>

                    <button
                        type="button"
                        className="primary-button"
                        onClick={() => onNavigate("login")}
                    >
                        Log in to predict
                    </button>

                </div>

            ) : (

                <>

                    {/* User statistics */}

                    <div className="prediction-stats">

                        <div className="stat-item">

                            <span className="stat-label">
                                Total Points
                            </span>

                            <strong className="stat-value">
                                {totalPoints}
                            </strong>

                        </div>

                        <div className="stat-item">

                            <span className="stat-label">
                                Correct Predictions
                            </span>

                            <strong className="stat-value">
                                {correctPredictions}
                            </strong>

                        </div>

                    </div>

                    {/* Match status */}

                    {!match ? (

                        <p className="prediction-notice">
                            Loading match information...
                        </p>

                    ) : !isLive ? (

                        <p className="prediction-notice">
                            This match has ended.
                            Predictions are closed.
                        </p>

                    ) : !connected ? (

                        <p className="prediction-notice">
                            Waiting for live connection...
                        </p>

                    ) : (

                        <>

                            <div className="prediction-target">

                                Predict outcome of Ball {nextBall}

                            </div>

                            {existingPrediction ? (

                                <div className="success-message">

                                    Your prediction:{" "}

                                    <strong>
                                        {
                                            OUTCOMES.find(
                                                (outcome) =>
                                                    outcome.value ===
                                                    existingPrediction.predictedOutcome
                                            )?.label ||
                                            existingPrediction.predictedOutcome
                                        }
                                    </strong>

                                    <p>Waiting for the result...</p>

                                </div>

                            ) : (

                                <>

                                    <div className="prediction-options">

                                        {OUTCOMES.map((outcome) => (

                                            <button
                                                key={outcome.value}
                                                type="button"
                                                className={
                                                    `prediction-option ${
                                                        selectedOutcome ===
                                                        outcome.value
                                                            ? "selected"
                                                            : ""
                                                    }`
                                                }
                                                aria-pressed={
                                                    selectedOutcome ===
                                                    outcome.value
                                                }
                                                disabled={!canPredict}
                                                onClick={() =>
                                                    setSelection({
                                                        ballNumber: nextBall,
                                                        outcome: outcome.value
                                                    })
                                                }
                                            >

                                                <strong>
                                                    {outcome.symbol}
                                                </strong>

                                                <span>
                                                    {outcome.label}
                                                </span>

                                            </button>

                                        ))}

                                    </div>

                                    <button
                                        type="button"
                                        className="primary-button"
                                        disabled={
                                            !canPredict ||
                                            !selectedOutcome
                                        }
                                        onClick={handleSubmit}
                                    >

                                        {submitting
                                            ? "Submitting..."
                                            : "Submit Prediction"}

                                    </button>

                                </>
                            )}

                        </>
                    )}

                    {/* Feedback message */}

                    {feedback && (

                        <div
                            className={
                                feedback.type === "success"
                                    ? "success-message"
                                    : "error-message"
                            }
                            role={
                                feedback.type === "error"
                                    ? "alert"
                                    : "status"
                            }
                        >

                            {feedback.message}

                        </div>

                    )}

                    {/* Recent predictions */}

                    <div className="prediction-history">

                        <h3>My Recent Predictions</h3>

                        {predictions.length === 0 ? (

                            <p className="panel-subtitle">
                                You haven't made any predictions yet.
                            </p>

                        ) : (

                            <div className="prediction-history-list">

                                {[...predictions]
                                    .sort((a, b) =>
                                        new Date(b.createdAt) -
                                        new Date(a.createdAt)
                                    )
                                    .slice(0, 10)
                                    .map((prediction) => (

                                        <div
                                            key={prediction.id}
                                            className="prediction-history-item"
                                        >

                                            <div>

                                                <strong>
                                                    Ball {prediction.ballNumber}
                                                </strong>

                                                <p>
                                                    Predicted:{" "}
                                                    {prediction.predictedOutcome}
                                                </p>

                                                {prediction.actualOutcome && (

                                                    <p>
                                                        Actual:{" "}
                                                        {prediction.actualOutcome}
                                                    </p>

                                                )}

                                            </div>

                                            <div className="prediction-result">

                                                <span
                                                    className={
                                                        `prediction-status ${
                                                            prediction.status.toLowerCase()
                                                        }`
                                                    }
                                                >

                                                    {prediction.status}

                                                </span>

                                                <strong>
                                                    +{prediction.points || 0} pts
                                                </strong>

                                            </div>

                                        </div>

                                    ))}

                            </div>
                        )}

                    </div>

                </>
            )}

        </section>
    );
}
