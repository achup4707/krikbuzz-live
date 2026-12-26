
import { useState } from "react";

import {
    getPlayerImage,
    getPlayerInitials,
    getTeamColors
} from "../../utils/playerAssets";


function AvatarImage({
    source,
    playerName,
    initials
}) {

    const [failed, setFailed] = useState(false);

    if (!source || failed) {

        return (
            <span
                className="player-avatar-initials"
                aria-hidden="true"
            >
                {initials}
            </span>
        );
    }

    return (
        <img
            src={source}
            alt={playerName}
            loading="lazy"
            decoding="async"
            onError={() => setFailed(true)}
        />
    );
}


export default function PlayerAvatar({

    playerId,

    playerName = "Player",

    teamId,

    imageUrl,

    size = 40,

    variant = "circle",

    className = ""

}) {

    const source =
        getPlayerImage(playerId) || imageUrl || null;

    const initials =
        getPlayerInitials(playerName);

    const colors =
        getTeamColors(teamId);

    const isPortrait =
        variant === "portrait";

    return (

        <div

            className={
                `player-avatar ` +
                `${isPortrait ? "portrait" : "circle"} ` +
                className
            }

            role="img"

            aria-label={playerName}

            style={{

                width: size,

                height: isPortrait
                    ? Math.round(size * 1.25)
                    : size,

                background: colors.background,

                borderColor: colors.primary,

                fontSize: Math.max(
                    11,
                    Math.round(size * 0.30)
                )
            }}
        >

            <AvatarImage

                key={`${playerId}-${source}`}

                source={source}

                playerName={playerName}

                initials={initials}

            />

        </div>
    );
}
