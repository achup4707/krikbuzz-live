
import {

    Sparkles,

    ChevronRight

} from "lucide-react";


export default function LatestAnalysis({

    analysis,

    onViewAnalysis

}) {

    return (

        <section className="panel latest-analysis">

            <div className="panel-heading">

                <h3>

                    <Sparkles size={21} />

                    Match Intelligence

                </h3>

                {analysis && (

                    <span className="ai-label">

                        {analysis.source === "GEMINI_AI"

                            ? "Gemini AI"

                            : "Match Data"}

                    </span>

                )}

            </div>

            {analysis ? (

                <>

                    <h3>{analysis.title}</h3>

                    <div className="muted-text">

                        Innings {analysis.inningsNumber}

                        {" · "}

                        {analysis.overs} overs

                    </div>

                    <p className="analysis-description">

                        {analysis.analysis}

                    </p>

                </>

            ) : (

                <div className="empty-state">

                    Match insights will appear as the

                    simulation progresses.

                </div>

            )}

            <button

                className="secondary-button"

                onClick={onViewAnalysis}

            >

                View Full Match Analysis

                <ChevronRight size={17} />

            </button>

        </section>
    );
}
