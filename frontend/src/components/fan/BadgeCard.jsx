
import {
    Target,
    Crosshair,
    Flame,
    Crown,
    Zap,
    BrainCircuit,
    Rocket,
    Shield,
    Trophy,
    Medal,
    Lock,
    CheckCircle2
} from "lucide-react";


const badgeIcons = {

    FIRST_BLOOD: Target,

    SHARP_SHOOTER: Crosshair,

    ON_FIRE: Flame,

    PREDICTION_KING: Crown,

    QUICK_THINKER: Zap,

    CRICKET_EXPERT: BrainCircuit,

    SIX_MASTER: Rocket,

    WICKET_HUNTER: Shield,

    SERIES_CHAMPION: Trophy

};


const rarityColors = {

    COMMON: "#94A3B8",

    UNCOMMON: "#79A68A",

    RARE: "#6695D4",

    EPIC: "#A99ACD",

    LEGENDARY: "#D4AD46"

};


export default function BadgeCard({ badge }) {

    const Icon = badgeIcons[badge.badgeId] || Medal;

    const unlocked = Boolean(badge.unlocked);

    const rarity = badge.rarity || "COMMON";

    const color = rarityColors[rarity.toUpperCase()]
        || rarityColors.COMMON;


    return (

        <article

            className={
                `achievement-card ${
                    unlocked ? "unlocked" : "locked"
                }`
            }

            style={{
                "--badge-color": color
            }}

        >

            <div className="achievement-card-header">

                <span className="achievement-rarity">

                    {rarity}

                </span>

                {unlocked

                    ? <CheckCircle2 size={19} />

                    : <Lock size={18} />

                }

            </div>

            <div className="achievement-emblem">

                <Icon size={42} strokeWidth={1.6} />

            </div>

            <h3>{badge.name}</h3>

            <p>{badge.description}</p>

            <div className="achievement-category">

                {(badge.category || "Achievement")
                    .replaceAll("_", " ")}

            </div>

            <div className="achievement-card-footer">

                {unlocked ? (

                    <>

                        <span className="achievement-unlocked-label">

                            <CheckCircle2 size={15} />

                            Unlocked

                        </span>

                        {badge.unlockedAt && (

                            <small>

                                {new Date(badge.unlockedAt)
                                    .toLocaleDateString("en-IN", {

                                        day: "numeric",

                                        month: "short",

                                        year: "numeric",

                                        timeZone: "Asia/Kolkata"

                                    })}

                            </small>

                        )}

                    </>

                ) : (

                    <span className="achievement-locked-label">

                        <Lock size={14} />

                        Not yet unlocked

                    </span>

                )}

            </div>

        </article>
    );
}
