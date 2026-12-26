
import { useState } from "react";

import { Users, RefreshCw } from "lucide-react";

import TeamFlag from "./TeamFlag";

import TeamSquadView from "./TeamSquadView";

import PlayerProfileModal from "./PlayerProfileModal";


export default function SquadsView({

    squads = [],

    battingStats = [],

    bowlingStats = [],

    loading = false,

    error = null,

    onRetry

}) {

    const [selectedTeamId, setSelectedTeamId] =
        useState("IND");

    const [selectedPlayer, setSelectedPlayer] =
        useState(null);


    const selectedSquad = squads.find(

        squad => squad.teamId === selectedTeamId

    ) || squads[0];


    if (loading && squads.length === 0) {

        return (

            <section className="panel empty-state">

                Loading team squads...

            </section>

        );
    }


    if (error && squads.length === 0) {

        return (

            <section className="panel empty-state">

                <p>{error}</p>

                <button

                    className="primary-button"

                    onClick={onRetry}

                >

                    <RefreshCw size={16} />

                    Try Again

                </button>

            </section>

        );
    }


    return (

        <div className="squads-view">

            <div className="page-heading">

                <div>

                    <span className="eyebrow">

                        MATCH CENTRE

                    </span>

                    <h1>

                        <Users size={27} />

                        Team Squads

                    </h1>

                    <p>

                        Meet the players of the simulated

                        India vs Australia T20 Series.

                    </p>

                </div>

            </div>

            {error && (

                <div className="connection-warning">

                    {error}. Displaying last available squad data.

                </div>

            )}

            <div className="team-selection-tabs">

                {squads.map(squad => (

                    <button

                        key={squad.teamId}

                        className={

                            `team-selection-tab ${

                                selectedSquad?.teamId === squad.teamId

                                    ? "active"

                                    : ""

                            }`

                        }

                        aria-pressed={
                            selectedSquad?.teamId === squad.teamId
                        }

                        onClick={() =>

                            setSelectedTeamId(squad.teamId)

                        }

                    >

                        <TeamFlag

                            teamId={squad.teamId}

                            teamName={squad.teamName}

                            flagCode={squad.flagCode}

                            size={36}

                        />

                        <div>

                            <strong>{squad.teamName}</strong>

                            <small>

                                {squad.totalPlayers} players

                            </small>

                        </div>

                    </button>

                ))}

            </div>

            <TeamSquadView

                squad={selectedSquad}

                onSelectPlayer={setSelectedPlayer}

            />

            <PlayerProfileModal

                player={selectedPlayer}

                battingStats={battingStats}

                bowlingStats={bowlingStats}

                onClose={() => setSelectedPlayer(null)}

            />

        </div>
    );
}

