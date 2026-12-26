
import { ChartLine } from "lucide-react";

import TeamFlag from "../players/TeamFlag";


export default function WinProbabilityCard({

    probability

}) {

    if (!probability) {

        return (

            <section className="panel empty-state">

                Win probability is currently unavailable.

            </section>
        );
    }


    const team1Probability = Math.min(

        100,

        Math.max(
            0,
            Number(probability.team1WinProbability ?? 50)
        )

    );

    const team2Probability = 100 - team1Probability;


    const completed =
        probability.matchStatus === "COMPLETED";

    const upcoming =
        probability.matchStatus === "UPCOMING";


    return (

        <section className="panel win-probability-card">

            <div className="panel-heading">

                <h3>

                    <ChartLine size={21} />

                    Win Probability

                </h3>

                <span className="muted-text">

                    {completed

                        ? "Final Result"

                        : upcoming

                            ? "Pre-match Estimate"

                            : "Live Estimate"}

                </span>

            </div>

            <div className="probability-teams">

                <div className="probability-team india">

                    <TeamFlag

                        teamName={probability.team1}

                        size={42}

                    />

                    <span>{probability.team1}</span>

                    <strong>

                        {team1Probability.toFixed(1)}%

                    </strong>

                </div>

                <div className="probability-team australia">

                    <TeamFlag

                        teamName={probability.team2}

                        size={42}

                    />

                    <span>{probability.team2}</span>

                    <strong>

                        {team2Probability.toFixed(1)}%

                    </strong>

                </div>

            </div>

            <div

                className="probability-bar"

                role="img"

                aria-label={
                    `${probability.team1}: ${team1Probability.toFixed(1)}%, ` +
                    `${probability.team2}: ${team2Probability.toFixed(1)}%`
                }

            >

                <div

                    className="probability-bar-india"

                    style={{
                        width: `${team1Probability}%`,
                        backgroundColor: "#3975C6"
                    }}

                />

                <div

                    className="probability-bar-australia"

                    style={{
                        width: `${team2Probability}%`,
                        backgroundColor: "#D4AD46"
                    }}

                />

            </div>

            <div className="probability-favorite">

                {completed

                    ? team1Probability === 50

                        ? "Match tied"

                        : `${team1Probability > 50
                            ? probability.team1
                            : probability.team2} won`

                    : team1Probability === 50

                        ? "Both teams have equal winning chances"

                        : `${team1Probability > 50
                            ? probability.team1
                            : probability.team2} currently favoured`
                }

            </div>

            <div className="table-note">

                Based on our statistical heuristic model.

                Estimates are not guaranteed outcomes.

            </div>

        </section>
    );
}
