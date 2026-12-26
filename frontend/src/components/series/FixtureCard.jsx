
import {
    CalendarDays,
    MapPin,
    Radio,
    Trophy,
    ChevronRight,
    ClipboardList
} from "lucide-react";

import TeamFlag from "../players/TeamFlag";

import PlayerAvatar from "../players/PlayerAvatar";


function formatDateTime(value) {

    if (!value) {
        return "To be announced";
    }

    const date = new Date(value);

    if (Number.isNaN(date.getTime())) {
        return "To be announced";
    }

    return new Intl.DateTimeFormat("en-IN", {

        day: "numeric",
        month: "short",
        year: "numeric",
        hour: "numeric",
        minute: "2-digit",
        hour12: true,
        timeZone: "Asia/Kolkata"

    }).format(date) + " IST";
}


function FixtureTeam({

    teamId,
    teamName,
    flagCode,
    runs,
    wickets,
    overs,
    winner

}) {

    return (

        <div className={
            `schedule-team ${winner ? "winning-team" : ""}`
        }>

            <TeamFlag

                teamId={teamId}

                teamName={teamName}

                flagCode={flagCode}

                size={42}

            />

            <div className="schedule-team-name">

                <strong>{teamName}</strong>

                {winner && (

                    <Trophy

                        size={16}

                        className="gold-icon"

                    />

                )}

            </div>

            <div className="schedule-team-score">

                {runs != null ? (

                    <>

                        <strong>
                            {runs}/{wickets}
                        </strong>

                        <small>
                            ({overs || "0.0"} ov)
                        </small>

                    </>

                ) : (

                    <span className="muted-text">
                        —
                    </span>

                )}

            </div>

        </div>
    );
}


export default function FixtureCard({

    fixture,

    selected = false,

    onSelectMatch,

    onViewScorecard

}) {

    if (!fixture) {
        return null;
    }

    const status = fixture.status || "UPCOMING";

    const live = status === "LIVE";

    const completed = status === "COMPLETED";

    const upcoming = status === "UPCOMING";


    function isWinner(teamId, teamName) {

        return completed &&

            Boolean(fixture.winner) &&

            (
                fixture.winner === teamId ||

                fixture.winner === teamName
            );
    }


    return (

        <article className={
            `panel schedule-fixture-card ${
                selected ? "selected-fixture" : ""
            }`
        }>

            <div className="schedule-fixture-header">

                <div>

                    <span className="eyebrow">

                        {fixture.seriesName}

                    </span>

                    <h3>

                        Match {fixture.matchNumber}

                        {" · "}

                        {fixture.format || "T20"}

                    </h3>

                </div>

                <span className={
                    `match-status ${status.toLowerCase()}`
                }>

                    {live && <Radio size={15} />}

                    {completed && <Trophy size={15} />}

                    {upcoming && <CalendarDays size={15} />}

                    {status}

                </span>

            </div>

            <div className="schedule-fixture-meta">

                <div>

                    <CalendarDays size={16} />

                    <span>

                        {formatDateTime(fixture.scheduledAt)}

                    </span>

                </div>

                <div>

                    <MapPin size={16} />

                    <span>{fixture.venue}</span>

                </div>

            </div>

            <div className="schedule-teams">

                <FixtureTeam

                    teamId={fixture.team1Id}

                    teamName={fixture.team1Name}

                    flagCode={fixture.team1FlagCode}

                    runs={fixture.team1Runs}

                    wickets={fixture.team1Wickets}

                    overs={fixture.team1Overs}

                    winner={isWinner(
                        fixture.team1Id,
                        fixture.team1Name
                    )}

                />

                <FixtureTeam

                    teamId={fixture.team2Id}

                    teamName={fixture.team2Name}

                    flagCode={fixture.team2FlagCode}

                    runs={fixture.team2Runs}

                    wickets={fixture.team2Wickets}

                    overs={fixture.team2Overs}

                    winner={isWinner(
                        fixture.team2Id,
                        fixture.team2Name
                    )}

                />

            </div>

            {completed && (

                <div className="fixture-result">

                    <Trophy size={18} />

                    <strong>

                        {fixture.result || "Match completed"}

                    </strong>

                </div>

            )}

            {live && (

                <div className="fixture-live-message">

                    <span className="live-dot" />

                    Innings {fixture.currentInnings}

                    {" · Match in progress"}

                </div>

            )}

            {upcoming && (

                <div className="fixture-upcoming-message">

                    Scheduled match · Yet to begin

                </div>

            )}

            {completed && fixture.playerOfMatchName && (

                <div className="fixture-player-of-match">

                    <PlayerAvatar

                        playerId={fixture.playerOfMatchId}

                        playerName={fixture.playerOfMatchName}

                        teamId={
                            fixture.playerOfMatchId?.slice(0, 3)
                        }

                        imageUrl={fixture.playerOfMatchImageUrl}

                        size={38}

                    />

                    <div>

                        <small>Player of the Match</small>

                        <strong>

                            {fixture.playerOfMatchName}

                        </strong>

                    </div>

                </div>

            )}

            <div className="fixture-actions">

                <button

                    className="primary-button"

                    onClick={() =>
                        onSelectMatch?.(fixture.matchId)
                    }

                >

                    {live

                        ? "Watch Live"

                        : completed

                            ? "Match Centre"

                            : "Match Details"}

                    <ChevronRight size={17} />

                </button>

                {!upcoming && (

                    <button

                        className="secondary-button"

                        onClick={() =>
                            onViewScorecard?.(fixture.matchId)
                        }

                    >

                        <ClipboardList size={17} />

                        Scorecard

                    </button>

                )}

            </div>

        </article>
    );
}
