
import { useState } from "react";

import {

    CalendarDays,

    RefreshCw,

    CalendarX

} from "lucide-react";

import FixtureCard from "./FixtureCard";

import ScheduleSummary from "./ScheduleSummary";


export default function ScheduleView({

    fixtures = [],

    selectedMatchId,

    loading = false,

    error = null,

    onRetry,

    onSelectMatch,

    onViewScorecard

}) {

    const [filter, setFilter] = useState("ALL");


    const filters = [

        ["ALL", "All Matches"],

        ["LIVE", "Live"],

        ["UPCOMING", "Upcoming"],

        ["COMPLETED", "Completed"]

    ];


    const filteredFixtures = fixtures

        .filter(fixture =>

            filter === "ALL" ||

            fixture.status === filter

        )

        .sort((a, b) =>

            a.matchNumber - b.matchNumber

        );


    function getFilterCount(status) {

        if (status === "ALL") {

            return fixtures.length;
        }

        return fixtures.filter(

            fixture => fixture.status === status

        ).length;
    }


    if (loading && fixtures.length === 0) {

        return (

            <section className="panel empty-state">

                Loading match schedule...

            </section>

        );
    }


    if (error && fixtures.length === 0) {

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

        <div className="schedule-view">

            <div className="page-heading">

                <div>

                    <span className="eyebrow">

                        SERIES CENTRE

                    </span>

                    <h1>

                        <CalendarDays size={27} />

                        Match Schedule

                    </h1>

                    <p>

                        India vs Australia T20 Series 2026

                        {" · "}

                        All times in IST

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

                    {error}. Displaying last available schedule.

                </div>

            )}

            <ScheduleSummary fixtures={fixtures} />

            <div className="filter-buttons schedule-filters">

                {filters.map(([value, label]) => (

                    <button

                        key={value}

                        className={
                            `filter-button ${
                                filter === value ? "active" : ""
                            }`
                        }

                        aria-pressed={filter === value}

                        onClick={() => setFilter(value)}

                    >

                        {value === "LIVE" && (

                            <span className="live-dot" />

                        )}

                        {label}

                        <span className="filter-count">

                            {getFilterCount(value)}

                        </span>

                    </button>

                ))}

            </div>

            <div className="schedule-fixtures-grid">

                {filteredFixtures.map(fixture => (

                    <FixtureCard

                        key={fixture.matchId}

                        fixture={fixture}

                        selected={
                            fixture.matchId === selectedMatchId
                        }

                        onSelectMatch={onSelectMatch}

                        onViewScorecard={onViewScorecard}

                    />

                ))}

            </div>

            {filteredFixtures.length === 0 && (

                <section className="panel empty-state">

                    <CalendarX size={38} />

                    <h3>No matches found</h3>

                    <p>

                        No matches are available for

                        the selected filter.

                    </p>

                    <button

                        className="secondary-button"

                        onClick={() => setFilter("ALL")}

                    >

                        View All Matches

                    </button>

                </section>

            )}

            <div className="table-note">

                This schedule belongs to the Krikbuzz Live

                simulated cricket series. Actual simulation

                start times may differ from scheduled times.

            </div>

        </div>
    );
}
