
import { Trophy, Medal, RefreshCw } from "lucide-react";

export default function LeaderboardView({
    entries = [],
    user,
    onRefresh
}) {
    return (
        <div className="leaderboard-view">

            <div className="page-heading">
                <div>
                    <span className="eyebrow">FAN ZONE</span>
                    <h1><Trophy size={27} /> Leaderboard</h1>
                    <p>Top cricket predictors across the platform.</p>
                </div>

                <button
                    className="secondary-button"
                    onClick={onRefresh}
                >
                    <RefreshCw size={16} /> Refresh
                </button>
            </div>

            <div className="leaderboard-podium">
                {entries.slice(0, 3).map(entry => (
                    <section
                        key={entry.userId}
                        className={`panel podium-card rank-${entry.rank}`}
                    >
                        <Medal size={36} />

                        <span>Rank {entry.rank}</span>

                        <h3>{entry.username}</h3>

                        <strong>{entry.totalPoints}</strong>

                        <small>POINTS</small>

                        <p>
                            {Number(entry.accuracy || 0).toFixed(1)}%
                            {" accuracy"}
                        </p>
                    </section>
                ))}
            </div>

            <section className="panel">

                <div className="panel-heading">
                    <h3>Overall Rankings</h3>
                </div>

                <div className="table-scroll">
                    <table className="stats-table">
                        <thead>
                            <tr>
                                <th>Rank</th>
                                <th>Username</th>
                                <th>Predictions</th>
                                <th>Correct</th>
                                <th>Accuracy</th>
                                <th>Points</th>
                            </tr>
                        </thead>

                        <tbody>
                            {entries.map(entry => (
                                <tr
                                    key={entry.userId}
                                    className={
                                        String(user?.id) ===
                                        String(entry.userId)
                                            ? "active-player-row" : ""
                                    }
                                >
                                    <td>{entry.rank}</td>

                                    <td>
                                        {entry.username}
                                        {String(user?.id) ===
                                            String(entry.userId) && " (You)"}
                                    </td>

                                    <td>{entry.totalPredictions}</td>

                                    <td>{entry.correctPredictions}</td>

                                    <td>
                                        {Number(entry.accuracy || 0)
                                            .toFixed(1)}%
                                    </td>

                                    <td className="highlight-stat">
                                        {entry.totalPoints}
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>

                {entries.length === 0 && (
                    <div className="empty-state">
                        No leaderboard entries yet.
                    </div>
                )}

            </section>

        </div>
    );
}

