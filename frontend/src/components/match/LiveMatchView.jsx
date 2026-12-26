
import LiveScoreboard from "./LiveScoreboard";

import CurrentPlayers from "./CurrentPlayers";

import RecentDeliveries from "./RecentDeliveries";

import BallCommentary from "./BallCommentary";


export default function LiveMatchView({

    match,

    deliveries = [],

    loading = false,

    error = null,

    onRetry,

    children

}) {

    if (loading && !match) {

        return (

            <section className="panel empty-state">

                Loading live match...

            </section>

        );
    }

    if (error && !match) {

        return (

            <section className="panel empty-state">

                <p>{error}</p>

                <button

                    className="primary-button"

                    onClick={onRetry}

                >

                    Try Again

                </button>

            </section>

        );
    }

    const currentInningsDeliveries = deliveries.filter(

        delivery =>
            delivery.inningsNumber === match?.currentInnings

    );

    return (

        <div className="live-match-view">

            {error && (

                <div className="connection-warning">

                    {error}. Displaying last available data.

                </div>

            )}

            <LiveScoreboard match={match} />

            <CurrentPlayers match={match} />

            <RecentDeliveries

                deliveries={currentInningsDeliveries}

            />

            {children}

            <BallCommentary

                key={match?.matchId || "match"}

                deliveries={deliveries}

            />

        </div>
    );
}
