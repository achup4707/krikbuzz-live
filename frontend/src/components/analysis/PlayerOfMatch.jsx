
import { Trophy, Award } from "lucide-react";

import PlayerAvatar from "../players/PlayerAvatar";

import TeamFlag from "../players/TeamFlag";

import { getTeamColors } from "../../utils/playerAssets";


function PerformanceMetric({ label, value }) {

    return (

        <div className="award-metric">

            <span>{label}</span>

            <strong>{value ?? "—"}</strong>

        </div>
    );
}


export default function PlayerOfMatch({

    player,

    matchStatus

}) {

    if (!player) {

        return (

            <section className="panel player-award-placeholder">

                <Trophy size={36} />

                <h3>Player of the Match</h3>

                <p className="muted-text">

                    {matchStatus === "COMPLETED"

                        ? "Player of the Match selection is pending."

                        : "The award will be announced after the match."}

                </p>

            </section>
        );
    }

    const colors = getTeamColors(player.teamId);

    return (

        <section

            className="player-of-match-card"

            style={{

                "--team-primary": colors.primary,

                "--team-background": colors.background

            }}

        >

            <div className="award-heading">

                <Trophy size={27} />

                <div>

                    <span className="eyebrow">

                        MATCH AWARDS

                    </span>

                    <h2>Player of the Match</h2>

                </div>

            </div>

            <div className="award-hero">

                <PlayerAvatar

                    playerId={player.playerId}

                    playerName={player.playerName}

                    teamId={player.teamId}

                    imageUrl={player.imageUrl}

                    size={220}

                    variant="portrait"

                />

                <div className="award-player-details">

                    <div className="profile-team">

                        <TeamFlag

                            teamId={player.teamId}

                            teamName={player.teamName}

                            flagCode={player.teamFlagCode}

                            size={34}

                        />

                        {player.teamName}

                    </div>

                    <h2>{player.playerName}</h2>

                    <p>

                        {(player.role || "Player")
                            .replaceAll("_", " ")}

                    </p>

                    <div className="award-impact-score">

                        <Award size={23} />

                        <strong>

                            {Number(player.totalImpact || 0)
                                .toFixed(1)}

                        </strong>

                        <span>Impact Score</span>

                    </div>

                    {player.winningTeam && (

                        <span className="award-winning-team">

                            Winning Team

                        </span>

                    )}

                </div>

            </div>

            {player.battingBalls > 0 && (

                <div className="award-performance">

                    <h3>Batting Performance</h3>

                    <div className="award-metrics">

                        <PerformanceMetric

                            label="Runs"

                            value={
                                `${player.battingRuns}` +
                                (!player.dismissed ? "*" : "")
                            }

                        />

                        <PerformanceMetric

                            label="Balls"

                            value={player.battingBalls}

                        />

                        <PerformanceMetric

                            label="Fours"

                            value={player.fours}

                        />

                        <PerformanceMetric

                            label="Sixes"

                            value={player.sixes}

                        />

                        <PerformanceMetric

                            label="Strike Rate"

                            value={
                                player.battingStrikeRate?.toFixed(2)
                            }

                        />

                    </div>

                </div>

            )}

            {player.bowlingBalls > 0 && (

                <div className="award-performance">

                    <h3>Bowling Performance</h3>

                    <div className="award-metrics">

                        <PerformanceMetric

                            label="Wickets"

                            value={player.bowlingWickets}

                        />

                        <PerformanceMetric

                            label="Overs"

                            value={player.bowlingOvers}

                        />

                        <PerformanceMetric

                            label="Runs Conceded"

                            value={player.bowlingRuns}

                        />

                        <PerformanceMetric

                            label="Maidens"

                            value={player.bowlingMaidens}

                        />

                        <PerformanceMetric

                            label="Economy"

                            value={
                                player.bowlingEconomy?.toFixed(2)
                            }

                        />

                    </div>

                </div>

            )}

            {player.reason && (

                <div className="award-reason">

                    <h3>Why this player?</h3>

                    <p>{player.reason}</p>

                </div>

            )}

            <div className="table-note">

                Selected using our match performance

                and player impact scoring system.

            </div>

        </section>
    );
}
