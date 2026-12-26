export default function FallOfWickets({
                                          deliveries = [],
                                          inningsNumber,
                                          totalWickets
                                      }) {
    const wickets = deliveries
        .filter(delivery =>
            delivery.inningsNumber === inningsNumber &&
            delivery.wicket
        )
        .sort((a, b) => a.ballNumber - b.ballNumber);

    return (
        <section className="panel fall-of-wickets">
            <div className="panel-heading">
                <h3>Fall of Wickets</h3>
                <span className="muted-text">
                    Innings {inningsNumber}
                </span>
            </div>

            {wickets.length === 0 ? (
                <div className="empty-state">
                    {totalWickets === 0
                        ? "No wickets have fallen."
                        : "Wicket history is currently unavailable."}
                </div>
            ) : (
                <div className="wicket-timeline">
                    {wickets.map(delivery => (
                        <div
                            className="wicket-timeline-item"
                            key={delivery.ballNumber}
                        >
                            <div className="wicket-timeline-marker">
                                {delivery.totalWickets}
                            </div>

                            <div className="wicket-timeline-content">
                                <strong>
                                    {delivery.totalRuns}/
                                    {delivery.totalWickets}
                                </strong>

                                <span>
                                    {delivery.dismissedPlayerName ||
                                        delivery.batterName}
                                </span>

                                <small>
                                    {delivery.overNumber} overs
                                </small>
                            </div>
                        </div>
                    ))}

                    {totalWickets > wickets.length && (
                        <div className="muted-text">
                            Complete wicket history is unavailable.
                        </div>
                    )}
                </div>
            )}
        </section>
    );
}