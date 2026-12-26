
import {
    Sparkles,
    Zap,
    Target,
    Trophy,
    ChartLine,
    ClipboardList
} from "lucide-react";


const analysisTypes = {

    POWERPLAY_ANALYSIS: {
        label: "Powerplay Analysis",
        icon: Zap
    },

    MID_INNINGS_ANALYSIS: {
        label: "Mid-Innings Analysis",
        icon: ChartLine
    },

    DEATH_OVERS_ANALYSIS: {
        label: "Death Overs Analysis",
        icon: Target
    },

    MOMENTUM_SHIFT: {
        label: "Momentum Shift",
        icon: Zap
    },

    INNINGS_SUMMARY: {
        label: "Innings Summary",
        icon: ClipboardList
    },

    MATCH_SUMMARY: {
        label: "Match Summary",
        icon: Trophy
    }
};


export default function AnalysisCard({

    analysis,

    featured = false

}) {

    if (!analysis) {
        return null;
    }

    const type = analysisTypes[analysis.analysisType] || {

        label: "Match Analysis",

        icon: Sparkles
    };

    const Icon = type.icon;

    const generatedByAI =
        analysis.source === "GEMINI_AI";

    return (

        <article

            className={
                `panel analysis-card ${
                    featured ? "featured-analysis" : ""
                }`
            }

        >

            <div className="analysis-card-header">

                <div className="analysis-type">

                    <Icon size={21} />

                    <span>{type.label}</span>

                </div>

                <span className="ai-label">

                    {generatedByAI && <Sparkles size={14} />}

                    {generatedByAI
                        ? "Gemini AI"
                        : "Match Data Analysis"}

                </span>

            </div>

            <h3>{analysis.title}</h3>

            <div className="analysis-match-context">

                <span>

                    Innings {analysis.inningsNumber}

                </span>

                <span>

                    {analysis.battingTeam}

                </span>

                <strong>

                    {analysis.runs}/{analysis.wickets}

                </strong>

                <span>

                    {analysis.overs} overs

                </span>

            </div>

            <p className="analysis-description">

                {analysis.analysis}

            </p>

            <div className="analysis-metrics">

                <div>

                    <span>Current Run Rate</span>

                    <strong>

                        {Number(analysis.currentRunRate || 0)
                            .toFixed(2)}

                    </strong>

                </div>

                {analysis.target > 0 && (

                    <>

                        <div>

                            <span>Target</span>

                            <strong>{analysis.target}</strong>

                        </div>

                        <div>

                            <span>Required Run Rate</span>

                            <strong>

                                {Number(
                                    analysis.requiredRunRate || 0
                                ).toFixed(2)}

                            </strong>

                        </div>

                    </>

                )}

                <div>

                    <span>India Win Probability</span>

                    <strong>

                        {Number(
                            analysis.team1WinProbability || 0
                        ).toFixed(1)}%

                    </strong>

                </div>

                <div>

                    <span>Australia Win Probability</span>

                    <strong>

                        {Number(
                            analysis.team2WinProbability || 0
                        ).toFixed(1)}%

                    </strong>

                </div>

            </div>

            {analysis.featuredPlayerName && (

                <div className="analysis-featured-player">

                    <Trophy size={17} />

                    <span>Featured Player:</span>

                    <strong>

                        {analysis.featuredPlayerName}

                    </strong>

                </div>

            )}

            {analysis.createdAt && (

                <div className="analysis-timestamp">

                    Generated at{" "}

                    {new Date(analysis.createdAt)
                        .toLocaleString("en-IN", {

                            timeZone: "Asia/Kolkata",

                            dateStyle: "medium",

                            timeStyle: "short"

                        })}

                    {" IST"}

                </div>

            )}

        </article>
    );
}
