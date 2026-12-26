export default function Scoreboard({ match }) {

    // Display loading state
    if (!match) {

        return (
            <section className="scoreboard-card">
                <p>Loading match information...</p>
            </section>
        );
    }

    const {
        team1,
        team2,
        battingTeam,
        runs,
        wickets,
        balls,
        totalOvers,
        status
    } = match;

    // Calculate completed overs
    const completedOvers = Math.floor(balls / 6);

    const remainingBallsInOver = balls % 6;

    const overs =
        `${completedOvers}.${remainingBallsInOver}`;

    // Calculate current run rate
    const runRate =
        balls > 0
            ? ((runs * 6) / balls).toFixed(2)
            : "0.00";

    // Calculate remaining deliveries
    const totalBalls = totalOvers * 6;

    const ballsRemaining =
        status === "COMPLETED"
            ? 0
            : Math.max(0, totalBalls - balls);

    // Calculate remaining wickets
    const wicketsRemaining =
        Math.max(0, 10 - wickets);

    // Calculate innings progress
    const progress =
        totalBalls > 0
            ? Math.min(100, (balls / totalBalls) * 100)
            : 0;

    const isLive = status === "LIVE";

    return (

        <section className="scoreboard-card">

            {/* Match header */}

            <div className="scoreboard-header">

                <div>

                    <p className="match-label">
                        KRikbuzz Demo Match
                    </p>

                    <h2 className="match-title">
                        {team1} vs {team2}
                    </h2>

                    <p className="match-format">
                        T20 · Simulated Match
                    </p>

                </div>

                <span
                    className={
                        `match-status ${
                            isLive
                                ? "live"
                                : "completed"
                        }`
                    }
                >

                    {isLive && (
                        <span className="live-dot" />
                    )}

                    {status}

                </span>

            </div>

            {/* Main score */}

            <div className="scoreboard-main">

                <p className="batting-team">
                    {battingTeam} batting
                </p>

                <div className="main-score">

                    <span className="score-value">
                        {runs}/{wickets}
                    </span>

                    <span className="score-overs">
                        ({overs}/{totalOvers} ov)
                    </span>

                </div>

                <p className="score-description">

                    {status === "COMPLETED"
                        ? "Demo innings completed"
                        : `${battingTeam} is batting`}

                </p>

            </div>

            {/* Match statistics */}

            <div className="scoreboard-stats">

                <div className="stat-item">

                    <span className="stat-label">
                        Current Run Rate
                    </span>

                    <strong className="stat-value">
                        {runRate}
                    </strong>

                </div>

                <div className="stat-item">

                    <span className="stat-label">
                        Balls Bowled
                    </span>

                    <strong className="stat-value">
                        {balls}
                    </strong>

                </div>

                <div className="stat-item">

                    <span className="stat-label">
                        Balls Remaining
                    </span>

                    <strong className="stat-value">
                        {ballsRemaining}
                    </strong>

                </div>

                <div className="stat-item">

                    <span className="stat-label">
                        Wickets in Hand
                    </span>

                    <strong className="stat-value">
                        {wicketsRemaining}
                    </strong>

                </div>

            </div>

            {/* Innings progress */}

            <div className="innings-progress">

                <div className="progress-header">

                    <span>Deliveries bowled</span>

                    <span>
                        {balls}/{totalBalls} balls
                    </span>

                </div>

                <div
                    className="progress-track"
                    role="progressbar"
                    aria-label="Scheduled deliveries bowled"
                    aria-valuenow={Math.round(progress)}
                    aria-valuemin={0}
                    aria-valuemax={100}
                >

                    <div
                        className="progress-fill"
                        style={{
                            width: `${progress}%`
                        }}
                    />

                </div>

            </div>

        </section>
    );
}
