
import { Crown } from "lucide-react";

import PlayerAvatar from "./PlayerAvatar";

import TeamFlag from "./TeamFlag";

import { getTeamColors } from "../../utils/playerAssets";


export default function CaptainHighlight({

    captain,

    squad,

    onSelect

}) {

    if (!captain || !squad) {
        return null;
    }

    const colors = getTeamColors(squad.teamId);

    return (

        <section

            className="captain-highlight"

            style={{

                "--team-primary": colors.primary,

                "--team-background": colors.background

            }}

        >

            <div className="captain-highlight-header">

                <TeamFlag

                    teamId={squad.teamId}

                    teamName={squad.teamName}

                    flagCode={squad.flagCode}

                    size={38}

                />

                <strong>{squad.teamName}</strong>

                <span className="captain-label">

                    <Crown size={16} />

                    TEAM CAPTAIN

                </span>

            </div>

            <div className="captain-highlight-body">

                <span

                    className="captain-background-number"

                    aria-hidden="true"

                >

                    {captain.jerseyNumber}

                </span>

                <PlayerAvatar

                    playerId={captain.playerId}

                    playerName={captain.playerName}

                    teamId={captain.teamId}

                    imageUrl={captain.imageUrl}

                    size={210}

                    variant="portrait"

                />

                <div className="captain-details">

                    <span className="eyebrow">

                        LEADING THE TEAM

                    </span>

                    <h2>{captain.playerName}</h2>

                    <p>

                        {(captain.role || "Player")
                            .replaceAll("_", " ")}

                    </p>

                    <span>{captain.battingStyle}</span>

                    <button

                        className="secondary-button"

                        onClick={() => onSelect?.(captain)}

                    >

                        View Captain Profile

                    </button>

                </div>

            </div>

        </section>
    );
}

