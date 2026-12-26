
import { useEffect, useRef } from "react";

import {
    X,
    Crown,
    UserRound,
    ChartNoAxesCombined
} from "lucide-react";

import PlayerAvatar from "./PlayerAvatar";

import TeamFlag from "./TeamFlag";


function ProfileMetric({ label, value }) {

    return (

        <div className="profile-metric">

            <span>{label}</span>

            <strong>{value ?? "—"}</strong>

        </div>
    );
}


export default function PlayerProfileModal({

    player,

    battingStats = [],

    bowlingStats = [],

    onClose

}) {

    const dialogRef = useRef(null);


    useEffect(() => {

        const dialog = dialogRef.current;

        if (player && dialog && !dialog.open) {

            dialog.showModal();
        }

        if (!player && dialog?.open) {

            dialog.close();
        }

    }, [player]);


    const batting = battingStats.find(

        item => item.playerId === player?.playerId

    );

    const bowling = bowlingStats.find(

        item => item.playerId === player?.playerId

    );


    return (

        <dialog

            ref={dialogRef}

            className="player-profile-modal"

            aria-label="Player profile"

            onCancel={event => {

                event.preventDefault();

                onClose?.();
            }}

            onClick={event => {

                if (event.target === event.currentTarget) {

                    onClose?.();
                }
            }}

        >

            {player && (

                <div className="player-profile-content">

                    <div className="profile-modal-header">

                        <h3>

                            <UserRound size={20} />

                            Player Profile

                        </h3>

                        <button

                            className="icon-button"

                            onClick={onClose}

                            aria-label="Close player profile"

                        >

                            <X size={22} />

                        </button>

                    </div>

                    <div className="profile-hero">

                        <PlayerAvatar

                            playerId={player.playerId}

                            playerName={player.playerName}

                            teamId={player.teamId}

                            imageUrl={player.imageUrl}

                            size={150}

                            variant="portrait"

                        />

                        <div className="profile-hero-details">

                            <div className="profile-team">

                                <TeamFlag

                                    teamId={player.teamId}

                                    teamName={player.teamName}

                                    flagCode={player.teamFlagCode}

                                    size={30}

                                />

                                {player.teamName}

                            </div>

                            <h2>{player.playerName}</h2>

                            <p>

                                {(player.role || "Player")
                                    .replaceAll("_", " ")}

                            </p>

                            {player.captain && (

                                <span className="captain-label">

                                    <Crown size={15} />

                                    Captain

                                </span>

                            )}

                        </div>

                    </div>

                    <div className="profile-metrics">

                        <ProfileMetric

                            label="Jersey Number"

                            value={player.jerseyNumber}

                        />

                        <ProfileMetric

                            label="Batting Style"

                            value={player.battingStyle}

                        />

                        <ProfileMetric

                            label="Bowling Style"

                            value={player.bowlingStyle}

                        />

                        <ProfileMetric

                            label="Squad Status"

                            value={
                                player.playingXI
                                    ? "Playing XI"
                                    : "Reserve"
                            }

                        />

                        <ProfileMetric

                            label="Batting Position"

                            value={player.battingOrder}

                        />

                        <ProfileMetric

                            label="Wicketkeeper"

                            value={
                                player.wicketKeeper ? "Yes" : "No"
                            }

                        />

                    </div>

                    <div className="profile-statistics">

                        <h3>

                            <ChartNoAxesCombined size={20} />

                            Series Performance

                        </h3>

                        <p className="muted-text">

                            Statistics from the simulated 2026 series.

                        </p>

                        {batting && (

                            <>

                                <h4>Batting</h4>

                                <div className="profile-metrics">

                                    <ProfileMetric

                                        label="Runs"

                                        value={batting.totalRuns}

                                    />

                                    <ProfileMetric

                                        label="Highest Score"

                                        value={
                                            `${batting.highestScore}` +
                                            (batting.highestScoreNotOut
                                                ? "*"
                                                : "")
                                        }

                                    />

                                    <ProfileMetric

                                        label="Average"

                                        value={
                                            batting.battingAverage
                                                ?.toFixed(2)
                                        }

                                    />

                                    <ProfileMetric

                                        label="Strike Rate"

                                        value={
                                            batting.strikeRate
                                                ?.toFixed(2)
                                        }

                                    />

                                    <ProfileMetric

                                        label="Fours"

                                        value={batting.fours}

                                    />

                                    <ProfileMetric

                                        label="Sixes"

                                        value={batting.sixes}

                                    />

                                </div>

                            </>

                        )}

                        {bowling && (

                            <>

                                <h4>Bowling</h4>

                                <div className="profile-metrics">

                                    <ProfileMetric

                                        label="Wickets"

                                        value={bowling.totalWickets}

                                    />

                                    <ProfileMetric

                                        label="Overs"

                                        value={bowling.totalOvers}

                                    />

                                    <ProfileMetric

                                        label="Economy"

                                        value={
                                            bowling.economy?.toFixed(2)
                                        }

                                    />

                                    <ProfileMetric

                                        label="Best Bowling"

                                        value={bowling.bestBowlingFigures}

                                    />

                                    <ProfileMetric

                                        label="Maidens"

                                        value={bowling.maidens}

                                    />

                                    <ProfileMetric

                                        label="Dot Balls"

                                        value={bowling.dotBalls}

                                    />

                                </div>

                            </>

                        )}

                        {!batting && !bowling && (

                            <div className="empty-state">

                                No series performance statistics available.

                            </div>

                        )}

                    </div>

                </div>

            )}

        </dialog>
    );
}
