
import { Users, ShieldCheck } from "lucide-react";

import TeamFlag from "./TeamFlag";

import PlayerCard from "./PlayerCard";

import CaptainHighlight from "./CaptainHighlight";


export default function TeamSquadView({

    squad,

    onSelectPlayer

}) {

    if (!squad) {

        return (

            <section className="panel empty-state">

                Squad information unavailable.

            </section>

        );
    }


    const playingXI = [...(squad.playingXI || [])]

        .sort((a, b) => a.battingOrder - b.battingOrder);


    const reserves = [...(squad.reserves || [])]

        .sort((a, b) => a.battingOrder - b.battingOrder);


    return (

        <div className="team-squad-view">

            <CaptainHighlight

                captain={squad.captain}

                squad={squad}

                onSelect={onSelectPlayer}

            />

            <section className="panel squad-overview">

                <div className="squad-team-heading">

                    <TeamFlag

                        teamId={squad.teamId}

                        teamName={squad.teamName}

                        flagCode={squad.flagCode}

                        size={46}

                    />

                    <h2>{squad.teamName} Squad</h2>

                </div>

                <div className="squad-overview-metrics">

                    <div>

                        <strong>{squad.totalPlayers}</strong>

                        <span>Total Players</span>

                    </div>

                    <div>

                        <strong>{squad.playingXICount}</strong>

                        <span>Playing XI</span>

                    </div>

                    <div>

                        <strong>{squad.reserveCount}</strong>

                        <span>Reserves</span>

                    </div>

                </div>

            </section>

            <section className="panel squad-player-section">

                <div className="panel-heading">

                    <h3>

                        <ShieldCheck size={21} />

                        Playing XI

                    </h3>

                    <span className="muted-text">

                        {playingXI.length} players

                    </span>

                </div>

                <div className="squad-player-grid">

                    {playingXI.map(player => (

                        <PlayerCard

                            key={player.playerId}

                            player={player}

                            onSelect={onSelectPlayer}

                        />

                    ))}

                </div>

            </section>

            <section className="panel squad-player-section">

                <div className="panel-heading">

                    <h3>

                        <Users size={21} />

                        Reserve Players

                    </h3>

                    <span className="muted-text">

                        {reserves.length} players

                    </span>

                </div>

                <div className="squad-player-grid">

                    {reserves.map(player => (

                        <PlayerCard

                            key={player.playerId}

                            player={player}

                            onSelect={onSelectPlayer}

                        />

                    ))}

                </div>

            </section>

        </div>
    );
}

