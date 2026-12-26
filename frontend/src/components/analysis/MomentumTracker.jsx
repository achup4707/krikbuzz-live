
import { useState } from "react";

import {

    TrendingUp,

    Zap

} from "lucide-react";

import DeliveryBadge from "../match/DeliveryBadge";


export default function MomentumTracker({

    history

}) {

    const [showAll, setShowAll] = useState(false);


    const deliveries = [...(history?.history || [])]

        .sort((a, b) => a.ballNumber - b.ballNumber);


    const shifts = [];


    for (let i = 1; i < deliveries.length; i++) {

        const previous = deliveries[i - 1];

        const current = deliveries[i];


        if (
            previous.inningsNumber !== current.inningsNumber
        ) {
            continue;
        }


        const change =

            current.team1WinProbability -

            previous.team1WinProbability;


        const magnitude = Math.abs(change);


        if (magnitude >= 3) {

            shifts.push({

                ...current,

                magnitude,

                benefitedTeam:

                    change > 0

                        ? history.team1

                        : history.team2

            });
        }
    }


    shifts.sort((a, b) =>

        b.magnitude - a.magnitude

    );


    const visible = showAll

        ? shifts

        : shifts.slice(0, 5);


    return (

        <section className="panel momentum-tracker">

            <div className="panel-heading">

                <h3>

                    <Zap size={21} />

                    Major Momentum Shifts

                </h3>

                <span className="muted-text">

                    Largest changes

                </span>

            </div>

            {visible.length === 0 && (

                <div className="empty-state">

                    No significant delivery-to-delivery

                    probability changes recorded yet.

                </div>

            )}

            <div className="momentum-list">

                {visible.map(delivery => (

                    <article

                        key={delivery.ballNumber}

                        className="momentum-item"

                    >

                        <DeliveryBadge

                            delivery={{

                                outcome: delivery.outcome,

                                wicket: delivery.outcome === "WICKET",

                                runs: ({

                                    DOT: 0,

                                    ONE: 1,

                                    TWO: 2,

                                    THREE: 3,

                                    FOUR: 4,

                                    SIX: 6

                                })[delivery.outcome] ?? 0

                            }}

                            size={38}

                        />

                        <div className="momentum-details">

                            <strong>

                                {delivery.bowlerName}

                                {" to "}

                                {delivery.batterName}

                            </strong>

                            <span>

                                Innings {delivery.inningsNumber}

                                {" · Over "}

                                {delivery.overNumber}

                            </span>

                            <small>

                                {delivery.outcome}

                                {" · Score "}

                                {delivery.runs}/{delivery.wickets}

                            </small>

                        </div>

                        <div className="momentum-change">

                            <strong>

                                <TrendingUp size={17} />

                                +{delivery.magnitude.toFixed(1)} pp

                            </strong>

                            <span>

                                {delivery.benefitedTeam}

                            </span>

                        </div>

                    </article>

                ))}

            </div>

            {shifts.length > 5 && (

                <button

                    className="secondary-button load-more-button"

                    onClick={() =>

                        setShowAll(previous => !previous)

                    }

                >

                    {showAll

                        ? "Show Top 5"

                        : "View All Momentum Shifts"}

                </button>

            )}

            <div className="table-note">

                Significant shifts are changes of at least

                3 percentage points between consecutive

                deliveries within the same innings.

            </div>

        </section>
    );
}
