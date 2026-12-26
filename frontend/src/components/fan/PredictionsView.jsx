
import { useState } from "react";
import { Target, Trophy, LogIn } from "lucide-react";
import { submitPrediction } from "../../services/api";

const outcomes = [
    ["DOT", "Dot Ball", "0"],
    ["ONE", "One Run", "1"],
    ["TWO", "Two Runs", "2"],
    ["THREE", "Three Runs", "3"],
    ["FOUR", "Four Runs", "4"],
    ["SIX", "Six Runs", "6"],
    ["WICKET", "Wicket", "W"]
];

export default function PredictionsView({
    user,
    token,
    match,
    predictionStatus,
    predictions = [],
    onNavigate,
    onRefresh
}) {
    const [selection, setSelection] = useState(null);
    const [submitting, setSubmitting] = useState(false);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");

    const nextBall = predictionStatus?.nextBallNumber;

    const selectedOutcome =
        selection?.ballNumber === nextBall
            ? selection.outcome
            : null;

    const canPredict =
        user &&
        match?.status === "LIVE" &&
        predictionStatus?.predictionsOpen &&
        !predictionStatus?.alreadyPredicted &&
        predictionStatus?.nextBallNumber ===
            match.totalDeliveries + 1;

    const correct = predictions.filter(
        item => item.status === "CORRECT"
    ).length;

    const resolved = predictions.filter(
        item => ["CORRECT", "INCORRECT"].includes(item.status)
    ).length;

    const points = predictions.reduce(
        (total, item) => total + (item.points || 0), 0
    );

    async function handleSubmit() {
        if (!canPredict || !selectedOutcome || submitting) {
            return;
        }

        setSubmitting(true);
        setMessage("");
        setError("");

        try {
            await submitPrediction({
                matchId: match.matchId,
                ballNumber: nextBall,
                predictedOutcome: selectedOutcome
            }, token);

            setMessage("Prediction submitted successfully.");
            setSelection(null);

        } catch (exception) {
            setError(exception.message ||
                "Unable to submit prediction.");
        } finally {
            setSubmitting(false);
            onRefresh?.();
        }
    }

    if (!user) {
        return (
            <section className="panel empty-state">
                <Target size={42} />
                <h2>Predict the Next Ball</h2>
                <p>Login to make predictions and earn points.</p>
                <button
                    className="primary-button"
                    onClick={() => onNavigate("login")}
                >
                    <LogIn size={18} /> Login
                </button>
            </section>
        );
    }

    return (
        <div className="predictions-view">

            <div className="page-heading">
                <div>
                    <span className="eyebrow">FAN ZONE</span>
                    <h1><Target size={26} /> Ball Predictions</h1>
                    <p>Predict the outcome of the next delivery.</p>
                </div>
            </div>

            <section className="panel">
                <div className="profile-metrics">
                    <div className="profile-metric">
                        <span>Total Predictions</span>
                        <strong>{predictions.length}</strong>
                    </div>
                    <div className="profile-metric">
                        <span>Correct</span>
                        <strong>{correct}</strong>
                    </div>
                    <div className="profile-metric">
                        <span>Accuracy</span>
                        <strong>
                            {resolved
                                ? (correct * 100 / resolved).toFixed(1)
                                : "0.0"}%
                        </strong>
                    </div>
                    <div className="profile-metric">
                        <span>Total Points</span>
                        <strong>{points}</strong>
                    </div>
                </div>
            </section>

            <section className="panel prediction-game">

                <div className="panel-heading">
                    <h3>Predict the Next Delivery</h3>
                    <span className="ai-label">
                        <Trophy size={15} /> 10 points
                    </span>
                </div>

                {match?.status === "LIVE" && predictionStatus && (
                    <div className="prediction-context">
                        <strong>
                            Innings {predictionStatus.inningsNumber}
                            {" · Over "}
                            {predictionStatus.nextOverNumber}
                        </strong>
                        <p>
                            {predictionStatus.bowlerName}
                            {" to "}
                            {predictionStatus.strikerName}
                        </p>
                    </div>
                )}

                <div className="prediction-options">
                    {outcomes.map(([value, label, symbol]) => (
                        <button
                            key={value}
                            className={`prediction-option ${
                                selectedOutcome === value
                                    ? "selected" : ""
                            }`}
                            disabled={!canPredict || submitting}
                            onClick={() => {
                                setSelection({
                                    ballNumber: nextBall,
                                    outcome: value
                                });
                                setMessage("");
                                setError("");
                            }}
                        >
                            <strong>{symbol}</strong>
                            <span>{label}</span>
                        </button>
                    ))}
                </div>

                <p className="muted-text">
                    {predictionStatus?.message ||
                        "Predictions are available during live matches."}
                </p>

                {predictionStatus?.alreadyPredicted && (
                    <p>
                        Your prediction:{" "}
                        <strong>
                            {predictionStatus.predictedOutcome}
                        </strong>
                    </p>
                )}

                {message && <p className="success-message">{message}</p>}
                {error && <p className="error-message">{error}</p>}

                <button
                    className="primary-button"
                    disabled={
                        !canPredict ||
                        !selectedOutcome ||
                        submitting
                    }
                    onClick={handleSubmit}
                >
                    {submitting ? "Submitting..." : "Submit Prediction"}
                </button>

            </section>

            <section className="panel">

                <div className="panel-heading">
                    <h3>My Prediction History</h3>
                </div>

                <div className="table-scroll">
                    <table className="stats-table">
                        <thead>
                            <tr>
                                <th>Match</th>
                                <th>Ball</th>
                                <th>Prediction</th>
                                <th>Actual</th>
                                <th>Status</th>
                                <th>Points</th>
                            </tr>
                        </thead>
                        <tbody>
                            {predictions.slice(0, 30).map(item => (
                                <tr key={item.id}>
                                    <td>{item.matchId}</td>
                                    <td>{item.ballNumber}</td>
                                    <td>{item.predictedOutcome}</td>
                                    <td>{item.actualOutcome || "—"}</td>
                                    <td>
                                        <span className={
                                            `prediction-status ${
                                                item.status.toLowerCase()
                                            }`
                                        }>
                                            {item.status}
                                        </span>
                                    </td>
                                    <td>{item.points}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>

                {predictions.length === 0 && (
                    <p className="empty-state">
                        No predictions submitted yet.
                    </p>
                )}

            </section>

        </div>
    );
}

