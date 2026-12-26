
import { useState, useRef } from "react";

import {

    ChartNoAxesCombined,

    RefreshCw,

    Sparkles

} from "lucide-react";

import SeriesOverview from "./SeriesOverview";

import SeriesStandings from "./SeriesStandings";

import SeriesLeaders from "./SeriesLeaders";

import BattingRankings from "./BattingRankings";

import BowlingRankings from "./BowlingRankings";

import PlayerProfileModal from "../players/PlayerProfileModal";

import { getPlayer } from "../../services/api";


export default function SeriesStatisticsView({

    series,

    standings = [],

    battingStats = [],

    bowlingStats = [],

    seriesAnalysis = null,

    loading = false,

    error = null,

    onRetry

}) {

    const [rankingType, setRankingType] =
        useState("BATTING");

    const [selectedPlayer, setSelectedPlayer] =
        useState(null);

    const [profileLoading, setProfileLoading] =
        useState(false);

    const [profileError, setProfileError] =
        useState(null);

    const profileRequestId = useRef(0);


    async function openPlayerProfile(player) {

        const requestId = ++profileRequestId.current;

        setProfileLoading(true);

        setProfileError(null);

        try {

            const profile = await getPlayer(player.playerId);

            if (requestId === profileRequestId.current) {

                setSelectedPlayer(profile);
            }

        } catch (exception) {

            if (requestId === profileRequestId.current) {

                setProfileError(

                    exception.message ||

                    "Unable to load player profile."

                );
            }

        } finally {

            if (requestId === profileRequestId.current) {

                setProfileLoading(false);
            }
        }
    }


    if (loading && !series) {

        return (

            <section className="panel empty-state">

                Loading series statistics...

            </section>

        );
    }


    if (error && !series) {

        return (

            <section className="panel empty-state">

                <p>{error}</p>

                <button

                    className="primary-button"

                    onClick={onRetry}

                >

                    <RefreshCw size={16} />

                    Try Again

                </button>

            </section>

        );
    }


    if (!series) {

        return (

            <section className="panel empty-state">

                Series information unavailable.

            </section>

        );
    }


    const leadingRunScorer =

        series.leadingRunScorer ||

        battingStats.find(player => player.rank === 1);


    const leadingWicketTaker =

        series.leadingWicketTaker ||

        bowlingStats.find(player => player.rank === 1);


    const standingsRows = standings.length > 0

        ? standings

        : series.standings || [];


    return (

        <div className="series-statistics-view">

            <div className="page-heading">

                <div>

                    <span className="eyebrow">

                        SERIES CENTRE

                    </span>

                    <h1>

                        <ChartNoAxesCombined size={27} />

                        Series Statistics

                    </h1>

                    <p>

                        Team standings, player rankings and

                        performance throughout the simulated series.

                    </p>

                </div>

            </div>

            {error && (

                <div className="connection-warning">

                    {error}. Displaying last available data.

                </div>

            )}

            <SeriesOverview series={series} />

            <SeriesStandings standings={standingsRows} />

            <SeriesLeaders

                leadingRunScorer={leadingRunScorer}

                leadingWicketTaker={leadingWicketTaker}

                onSelectPlayer={openPlayerProfile}

            />

            {profileLoading && (

                <div className="panel">

                    Loading player profile...

                </div>

            )}

            {profileError && (

                <div className="connection-warning">

                    {profileError}

                </div>

            )}

            <div className="filter-buttons ranking-tabs">

                <button

                    className={
                        `filter-button ${
                            rankingType === "BATTING" ? "active" : ""
                        }`
                    }

                    aria-pressed={rankingType === "BATTING"}

                    onClick={() => setRankingType("BATTING")}

                >

                    Batting Rankings

                </button>

                <button

                    className={
                        `filter-button ${
                            rankingType === "BOWLING" ? "active" : ""
                        }`
                    }

                    aria-pressed={rankingType === "BOWLING"}

                    onClick={() => setRankingType("BOWLING")}

                >

                    Bowling Rankings

                </button>

            </div>

            {rankingType === "BATTING" ? (

                <BattingRankings

                    players={battingStats}

                    onSelectPlayer={openPlayerProfile}

                />

            ) : (

                <BowlingRankings

                    players={bowlingStats}

                    onSelectPlayer={openPlayerProfile}

                />

            )}

            <section className="panel series-ai-analysis">

                <div className="panel-heading">

                    <h3>

                        <Sparkles size={20} />

                        AI Series Analysis

                    </h3>

                </div>

                {seriesAnalysis ? (

                    <>

                        <div className="ai-analysis-meta">

                            <span className="ai-label">

                                {seriesAnalysis.source === "GEMINI_AI"

                                    ? "Gemini AI"

                                    : "Match Data Analysis"}

                            </span>

                            <span className="muted-text">

                                After {seriesAnalysis.completedMatches}

                                {" matches"}

                            </span>

                        </div>

                        <h3>{seriesAnalysis.title}</h3>

                        <p>{seriesAnalysis.analysis}</p>

                    </>

                ) : (

                    <div className="empty-state">

                        Series analysis will appear after

                        completed matches are analysed.

                    </div>

                )}

            </section>

            <PlayerProfileModal

                player={selectedPlayer}

                battingStats={battingStats}

                bowlingStats={bowlingStats}

                onClose={() => setSelectedPlayer(null)}

            />

        </div>
    );
}
