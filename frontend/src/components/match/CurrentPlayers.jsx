
import PlayerAvatar from "../players/PlayerAvatar";


function BatterRow({ player }) {

    if (!player) {
        return null;
    }

    return (

        <tr>

            <td>

                <div className="player-table-identity">

                    <PlayerAvatar
                        playerId={player.playerId}
                        playerName={player.playerName}
                        teamId={player.teamId}
                        imageUrl={player.imageUrl}
                        size={28}
                    />

                    <span>

                        {player.playerName}

                        {player.striker && (

                            <strong className="striker-marker">
                                *
                            </strong>

                        )}

                    </span>

                </div>

            </td>

            <td className="highlight-stat">
                {player.runs}
            </td>

            <td>{player.balls}</td>

            <td>{player.fours}</td>

            <td>{player.sixes}</td>

            <td>
                {Number(player.strikeRate || 0).toFixed(2)}
            </td>

        </tr>
    );
}


export default function CurrentPlayers({ match }) {

    if (!match || match.status !== "LIVE") {
        return null;
    }

    const bowler = match.currentBowler;

    return (

        <section className="panel current-players">

            <div className="panel-heading">

                <h3>On the Field</h3>

                <span className="muted-text">
                    Innings {match.currentInnings}
                </span>

            </div>

            <div className="table-scroll">

                <table className="stats-table">

                    <thead>

                        <tr>

                            <th>Batters</th>
                            <th>R</th>
                            <th>B</th>
                            <th>4s</th>
                            <th>6s</th>
                            <th>SR</th>

                        </tr>

                    </thead>

                    <tbody>

                        <BatterRow player={match.striker} />

                        <BatterRow player={match.nonStriker} />

                    </tbody>

                </table>

            </div>

            {bowler && (

                <div className="table-scroll">

                    <table className="stats-table">

                        <thead>

                            <tr>

                                <th>Bowler</th>
                                <th>O</th>
                                <th>M</th>
                                <th>R</th>
                                <th>W</th>
                                <th>ECO</th>

                            </tr>

                        </thead>

                        <tbody>

                            <tr>

                                <td>

                                    <div className="player-table-identity">

                                        <PlayerAvatar
                                            playerId={bowler.playerId}
                                            playerName={bowler.playerName}
                                            teamId={bowler.teamId}
                                            imageUrl={bowler.imageUrl}
                                            size={28}
                                        />

                                        <span>
                                            {bowler.playerName}
                                        </span>

                                    </div>

                                </td>

                                <td>{bowler.overs}</td>

                                <td>{bowler.maidens}</td>

                                <td>{bowler.runs}</td>

                                <td className="highlight-stat">
                                    {bowler.wickets}
                                </td>

                                <td>
                                    {Number(bowler.economy || 0)
                                        .toFixed(2)}
                                </td>

                            </tr>

                        </tbody>

                    </table>

                </div>

            )}

            <div className="table-note">

                * Indicates the current striker

            </div>

        </section>
    );
}
