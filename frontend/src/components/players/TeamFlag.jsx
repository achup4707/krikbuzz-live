
import { useState } from "react";

import {
    getTeamFlag,
    getTeamColors
} from "../../utils/playerAssets";


function FlagImage({
    source,
    teamName,
    fallback
}) {

    const [failed, setFailed] = useState(false);

    if (!source || failed) {

        return (
            <span aria-hidden="true">
                {fallback}
            </span>
        );
    }

    return (

        <img

            src={source}

            alt={`${teamName} flag`}

            onError={() => setFailed(true)}

        />
    );
}


export default function TeamFlag({

    teamId,

    teamName = "",

    flagCode,

    size = 32,

    className = ""

}) {

    const source =

        getTeamFlag(flagCode) ||

        getTeamFlag(teamId) ||

        getTeamFlag(teamName);

    const colors =
        getTeamColors(teamId || teamName);

    const fallback =
        String(teamId || teamName || "?")
            .slice(0, 3)
            .toUpperCase();

    return (

        <div

            className={`team-flag ${className}`}

            style={{

                width: size,

                height: Math.round(size * 0.67),

                background: colors.background

            }}

            aria-label={`${teamName || teamId} flag`}

        >

            <FlagImage

                key={source || fallback}

                source={source}

                teamName={teamName || teamId}

                fallback={fallback}

            />

        </div>
    );
}
