
import {
    Radio,
    ClipboardList,
    Users,
    ChartNoAxesCombined,
    CalendarDays,
    ChartLine,
    Sparkles,
    Target,
    Trophy,
    MessageCircle,
    Bot,
    Medal,
    X
} from "lucide-react";


const navigationGroups = [

    {
        title: "MATCH CENTRE",

        items: [
            {
                id: "live",
                label: "Live Match",
                icon: Radio
            },
            {
                id: "scorecard",
                label: "Scorecard",
                icon: ClipboardList
            },
            {
                id: "squads",
                label: "Team Squads",
                icon: Users
            },
            {
                id: "probability",
                label: "Win Probability",
                icon: ChartLine
            },
            {
                id: "analysis",
                label: "AI Match Analysis",
                icon: Sparkles
            }
        ]
    },

    {
        title: "SERIES CENTRE",

        items: [
            {
                id: "series",
                label: "Series Statistics",
                icon: ChartNoAxesCombined
            },
            {
                id: "schedule",
                label: "Match Schedule",
                icon: CalendarDays
            }
        ]
    },

    {
        title: "FAN ZONE",

        items: [
            {
                id: "predictions",
                label: "Ball Predictions",
                icon: Target
            },
            {
                id: "leaderboard",
                label: "Leaderboard",
                icon: Trophy
            },
            {
                id: "chat",
                label: "Live Chat",
                icon: MessageCircle
            },
            {
                id: "ask",
                label: "Ask Krikbuzz",
                icon: Bot
            },
            {
                id: "badges",
                label: "My Achievements",
                icon: Medal
            }
        ]
    }
];


export default function Sidebar({

    activePage = "live",
    onNavigate,
    open = false,
    onClose

}) {

    function navigate(page) {

        onNavigate(page);

        onClose?.();
    }

    return (

        <>

            {open && (

                <button
                    className="sidebar-overlay"
                    onClick={onClose}
                    aria-label="Close navigation"
                />

            )}

            <aside className={
                `app-sidebar ${open ? "sidebar-open" : ""}`
            }>

                <div className="sidebar-mobile-header">

                    <strong>Navigation</strong>

                    <button
                        className="icon-button"
                        onClick={onClose}
                        aria-label="Close navigation"
                    >
                        <X size={22} />
                    </button>

                </div>

                <div className="sidebar-series-info">

                    <span className="eyebrow">
                        FEATURED SERIES
                    </span>

                    <strong>India vs Australia</strong>

                    <small>2026 · T20 · 5 Matches</small>

                </div>

                <nav aria-label="Main navigation">

                    {navigationGroups.map(group => (

                        <section
                            className="sidebar-group"
                            key={group.title}
                        >

                            <h3>{group.title}</h3>

                            {group.items.map(item => {

                                const Icon = item.icon;

                                const active =
                                    activePage === item.id;

                                return (

                                    <button

                                        key={item.id}

                                        className={
                                            `sidebar-link ${
                                                active ? "active" : ""
                                            }`
                                        }

                                        aria-current={
                                            active ? "page" : undefined
                                        }

                                        onClick={() =>
                                            navigate(item.id)
                                        }
                                    >

                                        <Icon size={19} />

                                        <span>{item.label}</span>

                                    </button>
                                );
                            })}

                        </section>

                    ))}

                </nav>

                <div className="sidebar-footer">

                    <span>Krikbuzz Live</span>

                    <small>Simulated Cricket Platform</small>

                </div>

            </aside>

        </>
    );
}
