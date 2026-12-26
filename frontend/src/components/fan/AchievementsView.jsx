
import { useState } from "react";

import {

    Medal,

    Trophy,

    Lock,

    RefreshCw,

    LogIn,

    Target

} from "lucide-react";

import BadgeCard from "./BadgeCard";

import AchievementSummary from "./AchievementSummary";

import RecentAchievements from "./RecentAchievements";


export default function AchievementsView({

    user,

    summary,

    loading = false,

    error = null,

    onRetry,

    onNavigate

}) {

    const [filter, setFilter] = useState("ALL");


    if (!user) {

        return (

            <section className="panel achievement-login-required">

                <Trophy size={52} />

                <h2>Unlock Your Cricket Achievements</h2>

                <p>

                    Sign in to earn badges, track your

                    prediction performance and build your

                    cricket achievement collection.

                </p>

                <button

                    className="primary-button"

                    onClick={() => onNavigate?.("login")}

                >

                    <LogIn size={18} />

                    Login to Continue

                </button>

                <button

                    className="secondary-button"

                    onClick={() => onNavigate?.("register")}

                >

                    Create an Account

                </button>

            </section>
        );
    }


    if (loading && !summary) {

        return (

            <section className="panel empty-state">

                Loading your achievements...

            </section>

        );
    }


    if (error && !summary) {

        return (

            <section className="panel empty-state">

                <p>{error}</p>

                <button

                    className="primary-button"

                    onClick={onRetry}

                >

                    <RefreshCw size={17} />

                    Try Again

                </button>

            </section>

        );
    }


    if (!summary) {

        return (

            <section className="panel empty-state">

                Achievement information is unavailable.

            </section>

        );
    }


    const badges = [...(summary.badges || [])]

        .sort((a, b) => a.displayOrder - b.displayOrder);


    const filtered = badges.filter(badge => {

        if (filter === "UNLOCKED") {

            return badge.unlocked;
        }

        if (filter === "LOCKED") {

            return !badge.unlocked;
        }

        return true;
    });


    const filters = [

        ["ALL", "All Badges", badges.length],

        [
            "UNLOCKED",
            "Unlocked",
            badges.filter(badge => badge.unlocked).length
        ],

        [
            "LOCKED",
            "Locked",
            badges.filter(badge => !badge.unlocked).length
        ]

    ];


    return (

        <div className="achievements-view">

            <div className="page-heading">

                <div>

                    <span className="eyebrow">

                        FAN ZONE

                    </span>

                    <h1>

                        <Medal size={28} />

                        My Achievements

                    </h1>

                    <p>

                        Earn badges, improve your predictions

                        and celebrate your cricket knowledge.

                    </p>

                </div>

                <button

                    className="secondary-button"

                    onClick={onRetry}

                    disabled={loading}

                >

                    <RefreshCw

                        size={17}

                        className={loading ? "spinning" : ""}

                    />

                    Refresh

                </button>

            </div>

            {error && (

                <div className="connection-warning">

                    {error}. Displaying last available achievements.

                </div>

            )}

            <AchievementSummary summary={summary} />

            <RecentAchievements badges={badges} />

            <section className="panel achievement-collection">

                <div className="panel-heading">

                    <h3>

                        <Trophy size={22} />

                        Badge Collection

                    </h3>

                    <span className="muted-text">

                        {summary.unlockedBadges} of {summary.totalBadges}

                        {" unlocked"}

                    </span>

                </div>

                <div className="filter-buttons">

                    {filters.map(([value, label, count]) => (

                        <button

                            key={value}

                            className={
                                `filter-button ${
                                    filter === value ? "active" : ""
                                }`
                            }

                            aria-pressed={filter === value}

                            onClick={() => setFilter(value)}

                        >

                            {value === "LOCKED" && (

                                <Lock size={14} />

                            )}

                            {label}

                            <span className="filter-count">

                                {count}

                            </span>

                        </button>

                    ))}

                </div>

                <div className="achievement-grid">

                    {filtered.map(badge => (

                        <BadgeCard

                            key={badge.badgeId}

                            badge={badge}

                        />

                    ))}

                </div>

                {filtered.length === 0 && (

                    <div className="empty-state">

                        No badges available for this filter.

                    </div>

                )}

            </section>

            <section className="panel achievement-prediction-cta">

                <Target size={32} />

                <div>

                    <h3>Ready for your next achievement?</h3>

                    <p>

                        Make ball predictions and improve

                        your prediction statistics.

                    </p>

                </div>

                <button

                    className="primary-button"

                    onClick={() => onNavigate?.("predictions")}

                >

                    Make Predictions

                </button>

            </section>

        </div>
    );
}
