
import { useState } from "react";

import PlayerAvatar from "../players/PlayerAvatar";


export default function BattingRankings({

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

        <section className="panel batting-rankings">

            <div className="panel-heading">

                <h3>Batting Rankings</h3>

                <span className="muted-text">

                    Ranked by runs

                </span>

            </div>

            <div className="table-scroll">

                <table className="stats-table rankings-table">

                    <thead>

                        <tr>

                            <th>Rank</th>
                            <th>Player</th>
                            <th>M</th>
                            <th>Inn</th>
                            <th>Runs</th>
                            <th>HS</th>
                            <th>Avg</th>
                            <th>SR</th>
                            <th>4s</th>
                            <th>6s</th>
                            <th>50s</th>
                            <th>100s</th>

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

                                <td>{player.innings}</td>

                                <td className="highlight-stat">

                                    {player.totalRuns}

                                </td>

                                <td>

                                    {player.highestScore}

                                    {player.highestScoreNotOut && "*"}

                                </td>

                                <td>

                                    {player.battingAverage?.toFixed(2)
                                        ?? "—"}

                                </td>

                                <td>

                                    {player.strikeRate?.toFixed(2)
                                        ?? "—"}

                                </td>

                                <td>{player.fours}</td>

                                <td>{player.sixes}</td>

                                <td>{player.fifties}</td>

                                <td>{player.hundreds}</td>

                            </tr>

                        ))}

                        {visible.length === 0 && (

                            <tr>

                                <td colSpan={12} className="empty-state">

                                    No batting rankings available.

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
