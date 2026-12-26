import { useAuth } from "../context/AuthContext";

export default function Leaderboard({ entries = [] }) {

    const { user } = useAuth();

    // Display users according to backend ranking

    const rankedEntries = [...entries].sort(
        (a, b) => a.rank - b.rank
    );

    // Display medals for the top three users

    function getRankDisplay(rank) {

        switch (rank) {

            case 1:
                return "🥇";

            case 2:
                return "🥈";

            case 3:
                return "🥉";

            default:
                return `#${rank}`;
        }
    }

    return (

        <section className="panel leaderboard-card">

            {/* Panel header */}

            <div className="panel-header">

                <div>

                    <h2>Leaderboard</h2>

                    <p className="panel-subtitle">
                        Top cricket prediction champions
                    </p>

                </div>

                <span className="panel-icon">
                    🏆
                </span>

            </div>

            {/* Empty leaderboard */}

            {rankedEntries.length === 0 ? (

                <div className="empty-state">

                    <span className="empty-icon">
                        🏆
                    </span>

                    <h3>No rankings yet</h3>

                    <p>
                        Make predictions to earn points
                        and climb the leaderboard.
                    </p>

                </div>

            ) : (

                <div className="leaderboard-table-wrapper">

                    <table className="leaderboard-table">

                        <thead>

                        <tr>

                            <th>Rank</th>

                            <th>Player</th>

                            <th>Predictions</th>

                            <th>Correct</th>

                            <th>Accuracy</th>

                            <th>Points</th>

                        </tr>

                        </thead>

                        <tbody>

                        {rankedEntries.map((entry) => {

                            const isCurrentUser =
                                user?.id === entry.userId;

                            return (

                                <tr
                                    key={entry.userId}
                                    className={
                                        isCurrentUser
                                            ? "current-user-row"
                                            : ""
                                    }
                                >

                                    {/* Rank */}

                                    <td className="rank-cell">

                                        {getRankDisplay(
                                            entry.rank
                                        )}

                                    </td>

                                    {/* Player information */}

                                    <td>

                                        <div className="leaderboard-player">

                                                <span className="player-avatar">

                                                    {entry.username
                                                        ?.charAt(0)
                                                        .toUpperCase() || "U"}

                                                </span>

                                            <div>

                                                <strong>
                                                    {entry.username}
                                                </strong>

                                                {isCurrentUser && (

                                                    <span className="you-label">
                                                            {" "}(You)
                                                        </span>

                                                )}

                                            </div>

                                        </div>

                                    </td>

                                    {/* Total predictions */}

                                    <td>

                                        {entry.totalPredictions}

                                    </td>

                                    {/* Correct predictions */}

                                    <td>

                                        {entry.correctPredictions}

                                    </td>

                                    {/* Prediction accuracy */}

                                    <td className="accuracy-cell">

                                        {Number(
                                            entry.accuracy || 0
                                        ).toFixed(2)}%

                                    </td>

                                    {/* Total points */}

                                    <td className="points-cell">

                                        <strong>

                                            {entry.totalPoints}

                                        </strong>

                                    </td>

                                </tr>
                            );
                        })}

                        </tbody>

                    </table>

                </div>
            )}

            <div className="leaderboard-footer">

                <span>🎯</span>

                <p>
                    Every correct prediction earns 10 points.
                    Keep predicting to improve your rank!
                </p>

            </div>

        </section>
    );
}
