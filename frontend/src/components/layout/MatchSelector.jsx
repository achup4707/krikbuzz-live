
import { CalendarDays } from "lucide-react";

import TeamFlag from "../players/TeamFlag";


function formatMatchDate(value) {

    if (!value) {
        return "Date unavailable";
    }

    const date = new Date(value);

    if (Number.isNaN(date.getTime())) {
        return "Date unavailable";
    }

    return new Intl.DateTimeFormat("en-IN", {

        day: "numeric",
        month: "short",
        timeZone: "Asia/Kolkata"

    }).format(date);
}


export default function MatchSelector({

    fixtures = [],
    selectedMatchId,
    onSelectMatch

}) {

    return (

        <section className="match-selector">

            <div className="match-selector-heading">

                <CalendarDays size={18} />

                <strong>India vs Australia T20 Series</strong>

                <span>2026</span>

            </div>

            <div className="match-selector-list">

                {fixtures.map(match => {

                    const selected =
                        selectedMatchId === match.matchId;

                    const status =
                        match.status || "UPCOMING";

                    return (

                        <button

                            key={match.matchId}

                            className={
                                `match-selector-card ${
                                    selected ? "selected" : ""
                                }`
                            }

                            aria-pressed={selected}

                            onClick={() =>
                                onSelectMatch(match.matchId)
                            }
                        >

                            <div className="fixture-card-header">

                                <span>
                                    Match {match.matchNumber}
                                </span>

                                <span className={
                                    `match-status ${
                                        status.toLowerCase()
                                    }`
                                }>

                                    {status === "LIVE" && (
                                        <span className="live-dot" />
                                    )}

                                    {status}

                                </span>

                            </div>

                            <div className="fixture-team-row">

                                <TeamFlag
                                    teamId={match.team1Id}
                                    teamName={match.team1Name}
                                    flagCode={match.team1FlagCode}
                                    size={24}
                                />

                                <strong>
                                    {match.team1ShortName}
                                </strong>

                                <span className="fixture-score">

                                    {match.team1Runs != null
                                        ? `${match.team1Runs}/${match.team1Wickets}`
                                        : "—"}

                                </span>

                            </div>

                            <div className="fixture-team-row">

                                <TeamFlag
                                    teamId={match.team2Id}
                                    teamName={match.team2Name}
                                    flagCode={match.team2FlagCode}
                                    size={24}
                                />

                                <strong>
                                    {match.team2ShortName}
                                </strong>

                                <span className="fixture-score">

                                    {match.team2Runs != null
                                        ? `${match.team2Runs}/${match.team2Wickets}`
                                        : "—"}

                                </span>

                            </div>

                            <div className="fixture-card-footer">

                                {status === "COMPLETED"

                                    ? match.result || "Completed"

                                    : status === "LIVE"

                                        ? "Match in progress"

                                        : formatMatchDate(
                                            match.scheduledAt
                                        )
                                }

                            </div>

                        </button>
                    );
                })}

                {fixtures.length === 0 && (

                    <div className="empty-state">

                        No match fixtures available.

                    </div>

                )}

            </div>

        </section>
    );
}
