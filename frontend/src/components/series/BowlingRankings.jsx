
import { useState } from "react";

import PlayerAvatar from "../players/PlayerAvatar";


export default function BowlingRankings({

    players = [],

    onSelectPlayer

}) {

    const [showAll, setShowAll] = useState(false);

    const sorted = [...players].sort(

        (a, b) => a.rank - b.rank

    );

    const visible = showAll
        ? sorted
        : sorted.slice(0, 10);

    return (

        <section className="panel bowling-rankings">

            <div className="panel-heading">

                <h3>Bowling Rankings</h3>

                <span className="muted-text">

                    Ranked by wickets

                </span>

            </div>

            <div className="table-scroll">

                <table className="stats-table rankings-table">

                    <thead>

                        <tr>

                            <th>Rank</th>
                            <th>Player</th>
                            <th>M</th>
                            <th>O</th>
                            <th>W</th>
                            <th>R</th>
                            <th>BBI</th>
                            <th>Avg</th>
                            <th>ECO</th>
                            <th>SR</th>
                            <th>Dots</th>
                            <th>5W</th>

                        </tr>

                    </thead>

                    <tbody>

                        {visible.map(player => (

                            <tr

                                key={player.playerId}

                                className={
                                    player.rank === 1
                                        ? "ranking-leader-row"
                                        : ""
                                }

                            >

                                <td>

                                    <span className="ranking-number">

                                        {player.rank}

                                    </span>

                                </td>

                                <td>

                                    <button

                                        className="ranking-player-button"

                                        onClick={() =>
                                            onSelectPlayer?.(player)
                                        }

                                    >

                                        <PlayerAvatar

                                            playerId={player.playerId}

                                            playerName={player.playerName}

                                            teamId={player.teamId}

                                            imageUrl={player.imageUrl}

                                            size={32}

                                        />

                                        <div>

                                            <strong>

                                                {player.playerName}

                                            </strong>

                                            <small>

                                                {player.teamShortName}

                                            </small>

                                        </div>

                                    </button>

                                </td>

                                <td>{player.matches}</td>

                                <td>{player.totalOvers}</td>

                                <td className="highlight-stat">

                                    {player.totalWickets}

                                </td>

                                <td>{player.totalRuns}</td>

                                <td>{player.bestBowlingFigures}</td>

                                <td>

                                    {player.bowlingAverage?.toFixed(2)
                                        ?? "—"}

                                </td>

                                <td>

                                    {player.economy?.toFixed(2)
                                        ?? "—"}

                                </td>

                                <td>

                                    {player.bowlingStrikeRate?.toFixed(2)
                                        ?? "—"}

                                </td>

                                <td>{player.dotBalls}</td>

                                <td>{player.fiveWicketHauls}</td>

                            </tr>

                        ))}

                        {visible.length === 0 && (

                            <tr>

                                <td colSpan={12} className="empty-state">

                                    No bowling rankings available.

                                </td>

                            </tr>

                        )}

                    </tbody>

                </table>

            </div>

            {sorted.length > 10 && (

                <button

                    className="secondary-button load-more-button"

                    onClick={() => setShowAll(previous => !previous)}

                >

                    {showAll

                        ? "Show Top 10"

                        : `View All ${sorted.length} Players`}

                </button>

            )}

        </section>
    );
}
