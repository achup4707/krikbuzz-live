
import {

    ChartLine,

    RefreshCw,

    Info

} from "lucide-react";

import WinProbabilityCard from "./WinProbabilityCard";

import WinProbabilityChart from "./WinProbabilityChart";

import MomentumTracker from "./MomentumTracker";


export default function WinProbabilityView({

    probability,

    history,

    loading = false,

    error = null,

    onRetry

}) {

    if (loading && !probability) {

        return (

            <section className="panel empty-state">

                Loading win probability...

            </section>

        );
    }


    if (error && !probability) {

        return (

            <section className="panel empty-state">

                <p>{error}</p>

                <button

                    className="primary-button"

                    onClick={onRetry}

                >

                    <RefreshCw size={17} />

                    Try Again

                </button>

            </section>

        );
    }


    return (

        <div className="win-probability-view">

            <div className="page-heading">

                <div>

                    <span className="eyebrow">

                        MATCH CENTRE

                    </span>

                    <h1>

                        <ChartLine size={27} />

                        Win Probability

                    </h1>

                    <p>

                        Track winning chances and momentum

                        throughout the match.

                    </p>

                </div>

                <button

                    className="secondary-button"

                    onClick={onRetry}

                    disabled={loading}

                >

                    <RefreshCw

                        size={17}

                        className={loading ? "spinning" : ""}

                    />

                    Refresh

                </button>

            </div>

            {error && (

                <div className="connection-warning">

                    {error}. Displaying last available data.

                </div>

            )}

            <WinProbabilityCard

                probability={probability}

            />

            <WinProbabilityChart

                history={history}

            />

            <MomentumTracker

                history={history}

            />

            <section className="panel probability-model-info">

                <div className="panel-heading">

                    <h3>

                        <Info size={20} />

                        How Win Probability Works

                    </h3>

                </div>

                <p>

                    Our probability engine estimates each team's

                    winning chances using the current match

                    situation.

                </p>

                <div className="probability-model-factors">

                    {[

                        "Current score",

                        "Wickets remaining",

                        "Balls remaining",

                        "Current run rate",

                        "Required run rate",

                        "Chase target"

                    ].map(factor => (

                        <span

                            className="model-factor"

                            key={factor}

                        >

                            {factor}

                        </span>

                    ))}

                </div>

                <p className="muted-text">

                    Model: HEURISTIC_V1. This is a mathematical

                    estimation model, not a trained machine

                    learning model or betting prediction system.

                </p>

            </section>

        </div>
    );
}
