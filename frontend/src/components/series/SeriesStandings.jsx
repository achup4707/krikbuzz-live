
import { Trophy } from "lucide-react";

import TeamFlag from "../players/TeamFlag";


export default function SeriesStandings({

    standings = []

}) {

    const rows = [...standings].sort(

        (a, b) => a.rank - b.rank

    );

    return (

        <section className="panel series-standings">

            <div className="panel-heading">

                <h3>

                    <Trophy size={20} />

                    Series Standings

                </h3>

            </div>

            <div className="table-scroll">

                <table className="stats-table">

                    <thead>

                        <tr>

                            <th>Rank</th>
                            <th>Team</th>
                            <th>P</th>
                            <th>W</th>
                            <th>L</th>
                            <th>T</th>
                            <th>Pts</th>
                            <th>Win %</th>

                        </tr>

                    </thead>

                    <tbody>

                        {rows.map(team => (

                            <tr key={team.teamId}>

                                <td>{team.rank}</td>

                                <td>

                                    <div className="player-table-identity">

                                        <TeamFlag

                                            teamId={team.teamId}

                                            teamName={team.teamName}

                                            flagCode={team.flagCode}

                                            size={30}

                                        />

                                        <strong>

                                            {team.teamName}

                                        </strong>

                                        {team.seriesWinner && (

                                            <Trophy

                                                size={17}

                                                className="gold-icon"

                                            />

                                        )}

                                    </div>

                                </td>

                                <td>{team.matchesPlayed}</td>

                                <td>{team.matchesWon}</td>

                                <td>{team.matchesLost}</td>

                                <td>{team.matchesTied}</td>

                                <td className="highlight-stat">

                                    {team.points}

                                </td>

                                <td>

                                    {Number(team.winPercentage || 0)
                                        .toFixed(1)}%

                                </td>

                            </tr>

                        ))}

                        {rows.length === 0 && (

                            <tr>

                                <td colSpan={8} className="empty-state">

                                    Standings are not available yet.

                                </td>

                            </tr>

                        )}

                    </tbody>

                </table>

            </div>

            <div className="table-note">

                P: Played · W: Won · L: Lost · T: Tied

                {" · "}

                Win: 2 points · Tie: 1 point

            </div>

        </section>
    );
}

