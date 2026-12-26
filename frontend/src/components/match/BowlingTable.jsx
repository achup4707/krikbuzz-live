
import PlayerAvatar from "../players/PlayerAvatar";


export default function BowlingTable({

    players = [],

    teamId,

    teamName

}) {

    const bowlers = players.filter(

        player => player.balls > 0 || player.currentBowler

    );

    return (

        <div className="bowling-scorecard">

            <div className="scorecard-table-heading">

                <h3>{teamName} Bowling</h3>

            </div>

            <div className="table-scroll">

                <table className="stats-table full-scorecard-table">

                    <thead>

                        <tr>

                            <th>Bowler</th>
                            <th>O</th>
                            <th>M</th>
                            <th>R</th>
                            <th>W</th>
                            <th>0s</th>
                            <th>4s</th>
                            <th>6s</th>
                            <th>ECO</th>

                        </tr>

                    </thead>

                    <tbody>

                        {bowlers.map(player => (

                            <tr

                                key={player.playerId}

                                className={
                                    player.currentBowler
                                        ? "active-player-row"
                                        : ""
                                }

                            >

                                <td>

                                    <div className="player-table-identity">

                                        <PlayerAvatar

                                            playerId={player.playerId}

                                            playerName={player.playerName}

                                            teamId={teamId}

                                            imageUrl={player.imageUrl}

                                            size={28}

                                        />

                                        <span>

                                            {player.playerName}

                                            {player.captain && " (c)"}

                                            {player.currentBowler && (

                                                <strong className="striker-marker">
                                                    *
                                                </strong>

                                            )}

                                        </span>

                                    </div>

                                </td>

                                <td>{player.overs}</td>

                                <td>{player.maidens}</td>

                                <td>{player.runs}</td>

                                <td className="highlight-stat">
                                    {player.wickets}
                                </td>

                                <td>{player.dotBalls}</td>

                                <td>{player.fours}</td>

                                <td>{player.sixes}</td>

                                <td>
                                    {Number(player.economy || 0)
                                        .toFixed(2)}
                                </td>

                            </tr>

                        ))}

                        {bowlers.length === 0 && (

                            <tr>

                                <td colSpan={9} className="empty-state">

                                    No bowling statistics yet.

                                </td>

                            </tr>

                        )}

                    </tbody>

                </table>

            </div>

        </div>
    );
}
