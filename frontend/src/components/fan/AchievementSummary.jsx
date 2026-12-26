
import {

    Trophy,

    Medal,

    Lock,

    Award

} from "lucide-react";


export default function AchievementSummary({

    summary

}) {

    if (!summary) {
        return null;
    }

    const progress = Math.min(

        100,

        Math.max(0, summary.completionPercentage || 0)

    );


    const metrics = [

        {
            label: "Total Badges",
            value: summary.totalBadges,
            icon: Medal
        },

        {
            label: "Unlocked",
            value: summary.unlockedBadges,
            icon: Trophy
        },

        {
            label: "Locked",
            value: summary.lockedBadges,
            icon: Lock
        },

        {
            label: "Completion",
            value: `${progress.toFixed(1)}%`,
            icon: Award
        }

    ];


    return (

        <section className="panel achievement-summary">

            <div className="achievement-summary-heading">

                <div className="achievement-summary-icon">

                    <Trophy size={38} />

                </div>

                <div>

                    <span className="eyebrow">

                        FAN ACHIEVEMENTS

                    </span>

                    <h2>{summary.username}</h2>

                    <p>

                        Your cricket prediction journey

                    </p>

                </div>

            </div>

            <div className="achievement-summary-metrics">

                {metrics.map(metric => {

                    const Icon = metric.icon;

                    return (

                        <div

                            className="achievement-summary-metric"

                            key={metric.label}

                        >

                            <Icon size={22} />

                            <strong>{metric.value}</strong>

                            <span>{metric.label}</span>

                        </div>

                    );
                })}

            </div>

            <div className="achievement-progress">

                <div className="series-progress-label">

                    <span>Achievement Progress</span>

                    <strong>

                        {summary.unlockedBadges}

                        {" / "}

                        {summary.totalBadges}

                    </strong>

                </div>

                <div

                    className="progress-track"

                    role="progressbar"

                    aria-label="Achievement completion"

                    aria-valuemin={0}

                    aria-valuemax={100}

                    aria-valuenow={progress}

                >

                    <div

                        className="progress-fill"

                        style={{ width: `${progress}%` }}

                    />

                </div>

                <p className="muted-text">

                    {progress === 100

                        ? "Congratulations! All achievements unlocked."

                        : "Keep participating to unlock more achievements."}

                </p>

            </div>

        </section>
    );
}

