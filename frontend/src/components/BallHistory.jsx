export default function BallHistory({ balls = [] }) {

    // Display the latest delivery first
    const sortedBalls = [...balls].sort(
        (a, b) => b.ballNumber - a.ballNumber
    );

    // Convert ball number into cricket over format
    function formatOver(ballNumber) {

        const over = Math.floor((ballNumber - 1) / 6);

        const ball = ((ballNumber - 1) % 6) + 1;

        return `${over}.${ball}`;
    }

    // Determine the delivery result
    function getBallResult(ball) {

        if (ball.wicket) {
            return "W";
        }

        return String(ball.runs);
    }

    // Determine the colour of each delivery
    function getBallClass(ball) {

        if (ball.wicket) {
            return "ball-wicket";
        }

        if (ball.runs === 6) {
            return "ball-six";
        }

        if (ball.runs === 4) {
            return "ball-four";
        }

        if (ball.runs === 0) {
            return "ball-dot";
        }

        return "ball-normal";
    }

    // Format delivery timestamp
    function formatTime(timestamp) {

        if (!timestamp) {
            return "";
        }

        const date = new Date(timestamp);

        if (Number.isNaN(date.getTime())) {
            return "";
        }

        return date.toLocaleTimeString([], {
            hour: "2-digit",
            minute: "2-digit",
            second: "2-digit"
        });
    }

    return (

        <section className="panel ball-history-card">

            {/* Panel header */}

            <div className="panel-header">

                <div>

                    <h2>Ball-by-Ball Commentary</h2>

                    <p className="panel-subtitle">
                        Follow every delivery as it happens
                    </p>

                </div>

                <span className="count-badge">
                    {balls.length} balls
                </span>

            </div>

            {/* Recent deliveries */}

            {sortedBalls.length > 0 && (

                <div className="recent-deliveries">

                    <span className="recent-label">
                        Last 6 balls
                    </span>

                    <div className="recent-ball-list">

                        {sortedBalls
                            .slice(0, 6)
                            .reverse()
                            .map((ball) => (

                                <span
                                    key={ball.ballNumber}
                                    className={
                                        `ball-badge ${getBallClass(ball)}`
                                    }
                                    title={
                                        `Ball ${ball.ballNumber}: ${ball.commentary}`
                                    }
                                >

                                    {getBallResult(ball)}

                                </span>

                            ))}

                    </div>

                </div>
            )}

            {/* Empty state */}

            {sortedBalls.length === 0 ? (

                <div className="empty-state">

                    <span className="empty-icon">
                        🏏
                    </span>

                    <h3>Waiting for the first delivery</h3>

                    <p>
                        Ball-by-ball commentary will
                        appear here.
                    </p>

                </div>

            ) : (

                <div className="ball-history-list">

                    {sortedBalls.map((ball) => (

                        <article
                            key={ball.ballNumber}
                            className="ball-history-item"
                        >

                            {/* Over number */}

                            <div className="ball-over">

                                {formatOver(ball.ballNumber)}

                            </div>

                            {/* Delivery result */}

                            <span
                                className={
                                    `ball-badge ${getBallClass(ball)}`
                                }
                            >

                                {getBallResult(ball)}

                            </span>

                            {/* Commentary */}

                            <div className="ball-details">

                                <div className="ball-meta">

                                    <strong>
                                        Ball {ball.ballNumber}
                                    </strong>

                                    <span className="ball-time">

                                        {formatTime(
                                            ball.timestamp
                                        )}

                                    </span>

                                </div>

                                <p className="ball-commentary">

                                    {ball.commentary}

                                </p>

                                {/* AI-generated commentary */}

                                {ball.aiCommentary && (

                                    <div className="ai-commentary">

                                        <span className="ai-label">
                                            ✨ AI Commentary
                                        </span>

                                        <p>
                                            {ball.aiCommentary}
                                        </p>

                                    </div>

                                )}

                            </div>

                        </article>

                    ))}

                </div>
            )}

        </section>
    );
}
