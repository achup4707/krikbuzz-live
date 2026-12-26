
import { useState } from "react";

import {
    Sparkles,
    MessageSquare
} from "lucide-react";

import DeliveryBadge from "./DeliveryBadge";


export default function BallCommentary({

    deliveries = []

}) {

    const [innings, setInnings] = useState("ALL");

    const [filter, setFilter] = useState("ALL");

    const [visibleCount, setVisibleCount] = useState(20);

    const filtered = deliveries

        .filter(delivery => {

            if (
                innings !== "ALL" &&
                delivery.inningsNumber !== Number(innings)
            ) {

                return false;
            }

            if (filter === "WICKETS") {

                return delivery.wicket;
            }

            if (filter === "BOUNDARIES") {

                return !delivery.wicket &&
                    [4, 6].includes(delivery.runs);
            }

            if (filter === "AI") {

                return Boolean(delivery.aiCommentary);
            }

            return true;
        })

        .sort((a, b) => b.ballNumber - a.ballNumber);


    function changeInnings(value) {

        setInnings(value);

        setVisibleCount(20);
    }


    function changeFilter(value) {

        setFilter(value);

        setVisibleCount(20);
    }


    return (

        <section className="panel ball-commentary">

            <div className="panel-heading">

                <h3>

                    <MessageSquare size={19} />

                    Ball-by-Ball Commentary

                </h3>

                <span className="muted-text">
                    {filtered.length} deliveries
                </span>

            </div>

            <div className="commentary-filters">

                <div className="filter-buttons">

                    {[
                        ["ALL", "All Innings"],
                        ["1", "1st Innings"],
                        ["2", "2nd Innings"]

                    ].map(([value, label]) => (

                        <button

                            key={value}

                            className={
                                `filter-button ${
                                    innings === value ? "active" : ""
                                }`
                            }

                            onClick={() => changeInnings(value)}

                        >

                            {label}

                        </button>

                    ))}

                </div>

                <div className="filter-buttons">

                    {[
                        ["ALL", "All Balls"],
                        ["WICKETS", "Wickets"],
                        ["BOUNDARIES", "Boundaries"],
                        ["AI", "AI Commentary"]

                    ].map(([value, label]) => (

                        <button

                            key={value}

                            className={
                                `filter-button ${
                                    filter === value ? "active" : ""
                                }`
                            }

                            onClick={() => changeFilter(value)}

                        >

                            {label}

                        </button>

                    ))}

                </div>

            </div>

            <div className="commentary-list">

                {filtered.length === 0 && (

                    <div className="empty-state">

                        No matching deliveries available.

                    </div>

                )}

                {filtered.slice(0, visibleCount)
                    .map(delivery => (

                    <article

                        className={
                            `commentary-item ${
                                delivery.wicket ? "wicket-event" : ""
                            }`
                        }

                        key={delivery.ballNumber}

                    >

                        <div className="commentary-over">

                            <strong>
                                {delivery.overNumber}
                            </strong>

                            <small>
                                Inn {delivery.inningsNumber}
                            </small>

                        </div>

                        <DeliveryBadge
                            delivery={delivery}
                            size={36}
                        />

                        <div className="commentary-content">

                            <div className="commentary-player-line">

                                <strong>

                                    {delivery.bowlerName || "Bowler"}

                                    {" to "}

                                    {delivery.batterName || "Batter"}

                                </strong>

                                <span className="muted-text">

                                    {delivery.totalRuns}/
                                    {delivery.totalWickets}

                                </span>

                            </div>

                            <p>
                                {delivery.commentary}
                            </p>

                            {delivery.aiCommentary && (

                                <div className="ai-commentary-box">

                                    <div className="ai-label">

                                        <Sparkles size={14} />

                                        AI Commentary

                                    </div>

                                    <p>
                                        {delivery.aiCommentary}
                                    </p>

                                </div>

                            )}

                        </div>

                    </article>

                ))}

            </div>

            {filtered.length > visibleCount && (

                <button

                    className="secondary-button load-more-button"

                    onClick={() =>
                        setVisibleCount(previous => previous + 20)
                    }

                >

                    Load More Deliveries

                </button>

            )}

        </section>
    );
}
