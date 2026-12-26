
import {
    Radio,
    MapPin,
    Trophy,
    CalendarDays
} from "lucide-react";

import TeamFlag from "../players/TeamFlag";


function TeamScore({ team }) {

    if (!team) {
        return null;
    }

    return (

        <div className={
            `live-team-score ${team.batting ? "batting" : ""}`
        }>

            <div className="live-team-identity">

                <TeamFlag
                    teamId={team.teamId}
                    teamName={team.teamName}
                    flagCode={team.flagCode}
                    size={52}
                />

                <div>

                    <h2>{team.teamName}</h2>

                    <span className="muted-text">

                        {team.batting
                            ? "Batting"
                            : team.inningsStatus === "COMPLETED"
                                ? "Innings completed"
                                : team.shortName}

                    </span>

                </div>

            </div>

            <div className="live-team-total">

                {team.runs != null ? (

                    <>

                        <strong className="score-number">
                            {team.runs}/{team.wickets}
                        </strong>

                        <span className="muted-text">
                            ({team.overs || "0.0"} overs)
                        </span>

                    </>

                ) : (

                    <span className="muted-text">
                        Yet to bat
                    </span>

                )}

            </div>

        </div>
    );
}


function Metric({ label, value }) {

    return (

        <div className="score-metric">

            <span>{label}</span>

            <strong>{value}</strong>

        </div>
    );
}


export default function LiveScoreboard({ match }) {

    if (!match) {

        return (
            <section className="panel empty-state">
                Loading match information...
            </section>
        );
    }

    const live = match.status === "LIVE";

    const completed = match.status === "COMPLETED";

    const upcoming = match.status === "UPCOMING";

    const chasing = match.currentInnings === 2;

    return (

        <section className="panel live-scoreboard">

            <div className="scoreboard-header">

                <div>

                    <span className="eyebrow">
                        {match.seriesName}
                    </span>

                    <h2>
                        Match {match.matchNumber} · {match.format || "T20"}
                    </h2>

                    <div className="match-venue">

                        <MapPin size={15} />

                        {match.venue}

                    </div>

                </div>

                <span className={
                    `match-status ${match.status.toLowerCase()}`
                }>

                    {live && <Radio size={15} />}

                    {completed && <Trophy size={15} />}

                    {upcoming && <CalendarDays size={15} />}

                    {match.status}

                </span>

            </div>

            <div className="scoreboard-teams">

                <TeamScore team={match.team1} />

                <TeamScore team={match.team2} />

            </div>

            {live && (

                <>

                    <div className="scoreboard-summary">

                        {chasing

                            ? `${match.battingTeam} need ` +
                              `${match.runsRequired} runs from ` +
                              `${match.ballsRemaining} balls`

                            : `${match.battingTeam} batting · First innings`
                        }

                    </div>

                    <div className="score-metrics">

                        <Metric
                            label="Current Run Rate"
                            value={
                                Number(match.currentRunRate || 0)
                                    .toFixed(2)
                            }
                        />

                        <Metric
                            label="Balls Remaining"
                            value={match.ballsRemaining}
                        />

                        {chasing && (

                            <>

                                <Metric
                                    label="Target"
                                    value={match.target}
                                />

                                <Metric
                                    label="Required Run Rate"
                                    value={
                                        Number(match.requiredRunRate || 0)
                                            .toFixed(2)
                                    }
                                />

                            </>

                        )}

                    </div>

                </>

            )}

            {completed && (

                <div className="match-result-banner">

                    <Trophy size={22} />

                    <strong>
                        {match.result || "Match completed"}
                    </strong>

                </div>

            )}

            {upcoming && (

                <div className="upcoming-match-banner">

                    <CalendarDays size={18} />

                    <span>

                        {match.scheduledAt

                            ? new Date(match.scheduledAt)
                                .toLocaleString("en-IN", {
                                    timeZone: "Asia/Kolkata",
                                    dateStyle: "medium",
                                    timeStyle: "short"
                                }) + " IST"

                            : "Schedule to be announced"}

                    </span>

                </div>

            )}

        </section>
    );
}
