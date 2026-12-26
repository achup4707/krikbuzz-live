
import { Crown, ChevronRight } from "lucide-react";

import PlayerAvatar from "./PlayerAvatar";


export default function PlayerCard({

    player,

    onSelect,

    featured = false

}) {

    if (!player) {
        return null;
    }

    const role = (player.role || "Player")
        .replaceAll("_", " ");

    return (

        <button

            className={
                `player-card ${featured ? "featured-player" : ""}`
            }

            onClick={() => onSelect?.(player)}

        >

            <div className="player-card-top">

                <span className="jersey-number">

                    #{player.jerseyNumber ?? "—"}

                </span>

                {player.captain && (

                    <span className="captain-label">

                        <Crown size={15} />

                        Captain

                    </span>

                )}

            </div>

            <PlayerAvatar

                playerId={player.playerId}

                playerName={player.playerName}

                teamId={player.teamId}

                imageUrl={player.imageUrl}

                size={featured ? 180 : 100}

                variant="portrait"

            />

            <div className="player-card-info">

                <h3>{player.playerName}</h3>

                <span className="player-role">
                    {role}
                </span>

                {player.wicketKeeper && (

                    <small>Wicketkeeper</small>

                )}

            </div>

            <div className="player-card-footer">

                <span>View Profile</span>

                <ChevronRight size={16} />

            </div>

        </button>
    );
}

