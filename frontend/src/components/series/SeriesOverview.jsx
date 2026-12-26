
import { Trophy, CalendarDays } from "lucide-react";

import TeamFlag from "../players/TeamFlag";


export default function SeriesOverview({ series }) {

    if (!series) {
        return null;
    }

    const progress = Math.min(
        100,
        Math.max(0, series.completionPercentage || 0)
    );

    return (

        <section className="panel series-overview">

            <div className="panel-heading">

                <h3>

                    <Trophy size={21} />

                    Series Overview

                </h3>

                <span className={
                    `match-status ${series.status.toLowerCase()}`
                }>

                    {series.status}

                </span>

            </div>

            <h2>{series.seriesName}</h2>

            <div className="series-versus">

                <div className="series-team">

                    <TeamFlag
                        teamId={series.team1Id}
                        teamName={series.team1Name}
                        flagCode={series.team1FlagCode}
                        size={64}
                    />

                    <h3>{series.team1Name}</h3>

                </div>

                <div className="series-win-score">

                    <strong>

                        {series.team1Wins}

                        {" — "}

                        {series.team2Wins}

                    </strong>

                    <span>Series Score</span>

                </div>

                <div className="series-team">

                    <TeamFlag
                        teamId={series.team2Id}
                        teamName={series.team2Name}
                        flagCode={series.team2FlagCode}
                        size={64}
                    />

                    <h3>{series.team2Name}</h3>

                </div>

            </div>

            <div className="series-progress">

                <div className="series-progress-label">

                    <span>Series Progress</span>

                    <strong>

                        {series.completedMatches} / {series.totalMatches}

                    </strong>

                </div>

                <div

                    className="progress-track"

                    role="progressbar"

                    aria-label="Series completion"

                    aria-valuemin={0}

                    aria-valuemax={100}

                    aria-valuenow={progress}

                >

                    <div

                        className="progress-fill"

                        style={{ width: `${progress}%` }}

                    />

                </div>

            </div>

            <div className="series-overview-metrics">

                {[
                    ["Completed", series.completedMatches],
                    ["Live", series.liveMatches],
                    ["Upcoming", series.upcomingMatches],
                    ["Tied", series.tiedMatches]

                ].map(([label, value]) => (

                    <div key={label}>

                        <strong>{value}</strong>

                        <span>{label}</span>

                    </div>

                ))}

            </div>

            <div className="series-date-range">

                <CalendarDays size={17} />

                {series.startDate} — {series.endDate}

            </div>

            {series.result ? (

                <div className="match-result-banner">

                    <Trophy size={20} />

                    <strong>{series.result}</strong>

                </div>

            ) : series.leadingTeam ? (

                <div className="series-leader-banner">

                    <Trophy size={18} />

                    {series.leadingTeam} leads the series

                </div>

            ) : (

                <div className="series-leader-banner">

                    Series level

                </div>

            )}

        </section>
    );
}

