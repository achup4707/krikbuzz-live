
import PlayerAvatar from "../players/PlayerAvatar";


function getDismissalText(player) {

    if (!player.hasBatted) {
        return "Yet to bat";
    }

    if (!player.dismissed) {
        return "Not out";
    }

    if (player.dismissalType === "BOWLED") {

        return `b ${player.dismissedBy || ""}`.trim();
    }

    return [
        player.dismissalType,
        player.dismissedBy
    ].filter(Boolean).join(" ") || "Out";
}


export default function BattingTable({

    players = [],

    teamId,

    teamName

}) {

    const sortedPlayers = [...players].sort(

        (a, b) => a.battingPosition - b.battingPosition

    );

    const battedPlayers = sortedPlayers.filter(

        player => player.hasBatted

    );

    const remainingPlayers = sortedPlayers.filter(

        player => !player.hasBatted

    );

    return (

        <div className="batting-scorecard">

            <div className="scorecard-table-heading">

                <h3>{teamName} Batting</h3>

            </div>

            <div className="table-scroll">

                <table className="stats-table full-scorecard-table">

                    <thead>

                        <tr>

                            <th>Batter</th>
                            <th>R</th>
                            <th>B</th>
                            <th>4s</th>
                            <th>6s</th>
                            <th>SR</th>

                        </tr>

                    </thead>

                    <tbody>

                        {battedPlayers.map(player => (

                            <tr

                                key={player.playerId}

                                className={
                                    player.striker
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

                                        <div className="scorecard-player-details">

                                            <strong>

                                                {player.playerName}

                                                {player.captain && " (c)"}

                                                {player.wicketKeeper && " (wk)"}

                                                {player.striker && (

                                                    <span className="striker-marker">
                                                        *
                                                    </span>

                                                )}

                                            </strong>

                                            <small className={
                                                player.dismissed
                                                    ? "dismissal-text"
                                                    : "not-out-text"
                                            }>

                                                {getDismissalText(player)}

                                            </small>

                                        </div>

                                    </div>

                                </td>

                                <td className="highlight-stat">
                                    {player.runs}
                                </td>

                                <td>{player.balls}</td>

                                <td>{player.fours}</td>

                                <td>{player.sixes}</td>

                                <td>
                                    {Number(player.strikeRate || 0)
                                        .toFixed(2)}
                                </td>

                            </tr>

                        ))}

                        {battedPlayers.length === 0 && (

                            <tr>

                                <td colSpan={6} className="empty-state">

                                    No batting statistics yet.

                                </td>

                            </tr>

                        )}

                    </tbody>

                </table>

            </div>

            {remainingPlayers.length > 0 && (

                <div className="yet-to-bat">

                    <strong>Did not bat / Yet to bat</strong>

                    <div className="remaining-player-list">

                        {remainingPlayers.map(player => (

                            <span

                                className="remaining-player"

                                key={player.playerId}

                            >

                                {player.playerName}

                            </span>

                        ))}

                    </div>

                </div>

            )}

        </div>
    );
}
