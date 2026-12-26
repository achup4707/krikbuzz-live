
import { Award, Clock } from "lucide-react";

import BadgeCard from "./BadgeCard";


export default function RecentAchievements({

    badges = []

}) {

    const recent = badges

        .filter(badge => badge.unlocked)

        .sort((a, b) =>

            new Date(b.timestamp || b.unlockedAt || 0).getTime() -

            new Date(a.timestamp || a.unlockedAt || 0).getTime()

        )

        .slice(0, 3);


    return (

        <section className="panel recent-achievements">

            <div className="panel-heading">

                <h3>

                    <Clock size={20} />

                    Recently Unlocked

                </h3>

            </div>

            {recent.length === 0 ? (

                <div className="empty-state">

                    <Award size={36} />

                    <h3>Your journey starts here</h3>

                    <p>

                        Participate in ball predictions

                        to earn your first achievement.

                    </p>

                </div>

            ) : (

                <div className="recent-achievement-grid">

                    {recent.map(badge => (

                        <BadgeCard

                            key={badge.badgeId}

                            badge={badge}

                        />

                    ))}

                </div>

            )}

        </section>
    );
}
