
import {
    CalendarDays,
    Radio,
    CheckCircle2,
    Clock
} from "lucide-react";


export default function ScheduleSummary({

    fixtures = []

}) {

    const completed = fixtures.filter(

        fixture => fixture.status === "COMPLETED"

    ).length;


    const live = fixtures.filter(

        fixture => fixture.status === "LIVE"

    ).length;


    const upcoming = fixtures.filter(

        fixture => fixture.status === "UPCOMING"

    ).length;


    const metrics = [

        {
            label: "Total Matches",
            value: fixtures.length,
            icon: CalendarDays,
            type: "total"
        },

        {
            label: "Completed",
            value: completed,
            icon: CheckCircle2,
            type: "completed"
        },

        {
            label: "Live Now",
            value: live,
            icon: Radio,
            type: "live"
        },

        {
            label: "Upcoming",
            value: upcoming,
            icon: Clock,
            type: "upcoming"
        }
    ];


    return (

        <div className="schedule-summary-grid">

            {metrics.map(metric => {

                const Icon = metric.icon;

                return (

                    <section

                        key={metric.label}

                        className={
                            `panel schedule-summary-card ${metric.type}`
                        }

                    >

                        <div className="schedule-summary-icon">

                            <Icon size={23} />

                        </div>

                        <div>

                            <strong>{metric.value}</strong>

                            <span>{metric.label}</span>

                        </div>

                    </section>
                );
            })}

        </div>
    );
}
