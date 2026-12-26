
import { useState } from "react";

import {

    Sparkles,

    RefreshCw,

    BrainCircuit

} from "lucide-react";

import AnalysisCard from "./AnalysisCard";

import PlayerOfMatch from "./PlayerOfMatch";


const filters = [

    ["ALL", "All Insights"],

    ["POWERPLAY_ANALYSIS", "Powerplay"],

    ["MID_INNINGS_ANALYSIS", "Mid-Innings"],

    ["DEATH_OVERS_ANALYSIS", "Death Overs"],

    ["MOMENTUM_SHIFT", "Momentum"],

    ["INNINGS_SUMMARY", "Innings Summary"],

    ["MATCH_SUMMARY", "Match Summary"]

];


export default function MatchAnalysisView({

    match,

    analyses = [],

    playerOfMatch = null,

    loading = false,

    error = null,

    onRetry

}) {

    const [filter, setFilter] = useState("ALL");

    const [visibleCount, setVisibleCount] = useState(6);


    const sorted = [...analyses].sort((a, b) =>

        b.ballNumber - a.ballNumber ||

        new Date(b.createdAt || 0).getTime() -

        new Date(a.createdAt || 0).getTime()

    );


    const latest = sorted[0];


    const filtered = sorted.filter(analysis =>

        filter === "ALL" ||

        analysis.analysisType === filter

    );


    const history = filtered.filter(analysis =>

        filter !== "ALL" ||

        analysis.id !== latest?.id

    );


    if (loading && analyses.length === 0 && !playerOfMatch) {

        return (

            <section className="panel empty-state">

                Loading match analysis...

            </section>

        );
    }


    if (error && analyses.length === 0 && !playerOfMatch) {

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

        <div className="match-analysis-view">

            <div className="page-heading">

                <div>

                    <span className="eyebrow">

                        MATCH INTELLIGENCE

                    </span>

                    <h1>

                        <BrainCircuit size={28} />

                        AI Match Analysis

                    </h1>

                    <p>

                        Tactical insights, momentum changes,

                        performance analysis and match summaries.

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

                    {error}. Displaying last available analysis.

                </div>

            )}

            {match?.status === "COMPLETED" && (

                <PlayerOfMatch

                    player={playerOfMatch}

                    matchStatus={match.status}

                />

            )}

            <section className="panel analysis-overview">

                <div className="panel-heading">

                    <h3>

                        <Sparkles size={21} />

                        Analysis Overview

                    </h3>

                </div>

                <div className="analysis-overview-metrics">

                    <div>

                        <strong>{analyses.length}</strong>

                        <span>Total Insights</span>

                    </div>

                    <div>

                        <strong>

                            {analyses.filter(item =>

                                item.source === "GEMINI_AI"

                            ).length}

                        </strong>

                        <span>AI Generated</span>

                    </div>

                    <div>

                        <strong>

                            {analyses.filter(item =>

                                item.analysisType === "MOMENTUM_SHIFT"

                            ).length}

                        </strong>

                        <span>Momentum Shifts</span>

                    </div>

                    <div>

                        <strong>

                            {analyses.filter(item =>

                                item.analysisType === "INNINGS_SUMMARY"

                            ).length}

                        </strong>

                        <span>Innings Summaries</span>

                    </div>

                </div>

            </section>

            {latest && filter === "ALL" && (

                <div className="latest-analysis-section">

                    <h2>Latest Insight</h2>

                    <AnalysisCard

                        analysis={latest}

                        featured={true}

                    />

                </div>

            )}

            <div className="filter-buttons analysis-filters">

                {filters.map(([value, label]) => (

                    <button

                        key={value}

                        className={
                            `filter-button ${
                                filter === value ? "active" : ""
                            }`
                        }

                        aria-pressed={filter === value}

                        onClick={() => {

                            setFilter(value);

                            setVisibleCount(6);

                        }}

                    >

                        {label}

                    </button>

                ))}

            </div>

            <div className="analysis-history">

                <h2>

                    {filter === "ALL"

                        ? "Previous Insights"

                        : "Filtered Insights"}

                </h2>

                {history.map((analysis, index) =>

                    index < visibleCount && (

                        <AnalysisCard

                            key={analysis.id}

                            analysis={analysis}

                        />

                    )

                )}

                {history.length === 0 && (

                    <section className="panel empty-state">

                        <Sparkles size={32} />

                        <h3>No additional insights available</h3>

                        <p>

                            New analysis will appear at

                            important stages of the match.

                        </p>

                    </section>

                )}

                {history.length > visibleCount && (

                    <button

                        className="secondary-button load-more-button"

                        onClick={() =>

                            setVisibleCount(previous => previous + 6)

                        }

                    >

                        Load More Insights

                    </button>

                )}

            </div>

            <section className="panel analysis-disclaimer">

                <h3>About Match Intelligence</h3>

                <p>

                    Gemini generates insights using recorded

                    match statistics, player performances,

                    recent deliveries and estimated winning chances.

                    When Gemini is unavailable, the system provides

                    match-data-based analysis instead.

                </p>

                <p className="muted-text">

                    AI-generated insights may contain errors.

                    The recorded scorecard remains the authoritative

                    source for simulated match statistics.

                </p>

            </section>

        </div>
    );
}
