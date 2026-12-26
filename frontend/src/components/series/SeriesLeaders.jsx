
import { Trophy, Target } from "lucide-react";

import PlayerAvatar from "../players/PlayerAvatar";

import TeamFlag from "../players/TeamFlag";

import { getTeamColors } from "../../utils/playerAssets";


function LeaderCard({ player, type, onSelect }) {

    const batting = type === "batting";

    const title = batting
        ? "Leading Run Scorer"
        : "Leading Wicket Taker";

    const Icon = batting ? Trophy : Target;

    if (!player) {

        return (

            <section className="panel series-leader-card">

                <h3>{title}</h3>

                <div className="empty-state">

                    Statistics not available yet.

                </div>

            </section>

        );
    }

    const colors = getTeamColors(player.teamId);

    const metrics = batting

        ? [
            ["Matches", player.matches],
            ["Average", player.battingAverage?.toFixed(2)],
            ["Strike Rate", player.strikeRate?.toFixed(2)],
            [
                "Highest Score",
                `${player.highestScore}` +
                (player.highestScoreNotOut ? "*" : "")
            ]
        ]

        : [
            ["Matches", player.matches],
            ["Economy", player.economy?.toFixed(2)],
            ["Average", player.bowlingAverage?.toFixed(2)],
            ["Best Bowling", player.bestBowlingFigures]
        ];

    return (

        <section

            className={`series-leader-card ${type}-leader`}

            style={{

                "--team-primary": colors.primary,

                "--team-background": colors.background

            }}

        >

            <div className="leader-card-heading">

                <Icon size={21} />

                <h3>{title}</h3>

            </div>

            <div className="leader-card-hero">

                <PlayerAvatar

                    playerId={player.playerId}

                    playerName={player.playerName}

                    teamId={player.teamId}

                    imageUrl={player.imageUrl}

                    size={170}

                    variant="portrait"

                />

                <div className="leader-card-details">

                    <div className="profile-team">

                        <TeamFlag

                            teamId={player.teamId}

                            teamName={player.teamName}

                            flagCode={player.teamFlagCode}

                            size={28}

                        />

                        {player.teamName}

                    </div>

                    <h2>{player.playerName}</h2>

                    <div className="leader-primary-stat">

                        <strong>

                            {batting
                                ? player.totalRuns
                                : player.totalWickets}

                        </strong>

                        <span>

                            {batting ? "RUNS" : "WICKETS"}

                        </span>

                    </div>

                </div>

            </div>

            <div className="leader-card-metrics">

                {metrics.map(([label, value]) => (

                    <div key={label}>

                        <span>{label}</span>

                        <strong>{value ?? "—"}</strong>

                    </div>

                ))}

            </div>

            <button

                className="secondary-button"

                onClick={() => onSelect?.(player)}

            >

                View Player Profile

            </button>

        </section>
    );
}


export default function SeriesLeaders({

    leadingRunScorer,

    leadingWicketTaker,

    onSelectPlayer

}) {

    return (

        <div className="series-leaders-grid">

            <LeaderCard

                player={leadingRunScorer}

                type="batting"

                onSelect={onSelectPlayer}

            />

            <LeaderCard

                player={leadingWicketTaker}

                type="bowling"

                onSelect={onSelectPlayer}

            />

        </div>
    );
}

