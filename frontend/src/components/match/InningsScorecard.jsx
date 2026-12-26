
import { ChevronDown, ChevronUp } from "lucide-react";

import TeamFlag from "../players/TeamFlag";

import BattingTable from "./BattingTable";

import BowlingTable from "./BowlingTable";


export default function InningsScorecard({

    innings,

    expanded = true,

    onToggle

}) {

    if (!innings) {
        return null;
    }

    return (

        <section className="panel innings-scorecard">

            <button

                className="innings-scorecard-header"

                onClick={onToggle}

                aria-expanded={expanded}

            >

                <div className="innings-team-info">

                    <TeamFlag

                        teamId={innings.battingTeamId}

                        teamName={innings.battingTeamName}

                        flagCode={innings.battingTeamFlagCode}

                        size={40}

                    />

                    <div>

                        <h3>

                            {innings.battingTeamName}

                            {" "}

                            Innings

                        </h3>

                        <small>

                            Innings {innings.inningsNumber}

                            {" · "}

                            {innings.status}

                        </small>

                    </div>

                </div>

                <div className="innings-header-score">

                    <strong>

                        {innings.runs}/{innings.wickets}

                    </strong>

                    <small>

                        ({innings.overs} overs)

                    </small>

                </div>

                {expanded

                    ? <ChevronUp size={20} />

                    : <ChevronDown size={20} />

                }

            </button>

            {expanded && (

                <div className="innings-scorecard-body">

                    <BattingTable

                        players={innings.batting || []}

                        teamId={innings.battingTeamId}

                        teamName={innings.battingTeamName}

                    />

                    <div className="innings-totals">

                        <div>

                            <span>Extras</span>

                            <strong>
                                {innings.extras ?? 0}
                            </strong>

                        </div>

                        <div>

                            <span>Total</span>

                            <strong>

                                {innings.runs}/{innings.wickets}

                                {" "}

                                ({innings.overs} overs)

                            </strong>

                        </div>

                        <div>

                            <span>Run Rate</span>

                            <strong>

                                {Number(innings.runRate || 0)
                                    .toFixed(2)}

                            </strong>

                        </div>

                        {innings.target > 0 && (

                            <div>

                                <span>Target</span>

                                <strong>{innings.target}</strong>

                            </div>

                        )}

                    </div>

                    <BowlingTable

                        players={innings.bowling || []}

                        teamId={innings.bowlingTeamId}

                        teamName={innings.bowlingTeamName}

                    />

                    <div className="table-note">

                        (c) Captain · (wk) Wicketkeeper

                        {" · "}

                        * Current striker or bowler

                    </div>

                </div>

            )}

        </section>
    );
}
