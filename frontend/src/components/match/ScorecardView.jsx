import { useState } from "react";
import {
    ClipboardList,
    Trophy,
    MapPin,
    RefreshCw
} from "lucide-react";

import InningsScorecard from "./InningsScorecard";
import FallOfWickets from "./FallOfWickets";
import PlayerAvatar from "../players/PlayerAvatar";

export default function ScorecardView({
                                          scorecard,
                                          deliveries = [],
                                          loading = false,
                                          error = null,
                                          onRetry
                                      }) {
    const [collapsedInnings, setCollapsedInnings] =
        useState({});

    function toggleInnings(inningsNumber) {
        setCollapsedInnings(previous => ({
            ...previous,
            [inningsNumber]: !previous[inningsNumber]
        }));
    }

    if (loading && !scorecard) {
        return (
            <section className="panel empty-state">
                Loading scorecard...
            </section>
        );
    }

    if (error && !scorecard) {
        return (
            <section className="panel empty-state">
                <p>{error}</p>
                <button
                    className="primary-button"
                    onClick={onRetry}
                >
                    <RefreshCw size={16} />
                    Try Again
                </button>
            </section>
        );
    }

    if (!scorecard) {
        return (
            <section className="panel empty-state">
                Scorecard is currently unavailable.
            </section>
        );
    }

    const inningsList = [...(scorecard.innings || [])]
        .sort((a, b) => a.inningsNumber - b.inningsNumber);

    return (
        <div className="scorecard-view">
            <div className="page-heading">
                <div>
                    <span className="eyebrow">
                        MATCH CENTRE
                    </span>
                    <h1>
                        <ClipboardList size={26} />
                        Full Scorecard
                    </h1>
                    <p>
                        {scorecard.team1Name}
                        {" vs "}
                        {scorecard.team2Name}
                        {" · Match "}
                        {scorecard.matchNumber}
                    </p>
                </div>

                <span className={
                          `match-status ${
                              scorecard.status.toLowerCase()
                          }`
                      }>
                    {scorecard.status}
                </span>
            </div>

            {error && (
                <div className="connection-warning">
                    {error}. Displaying last available scorecard.
                </div>
            )}

            <section className="panel scorecard-match-info">
                <div className="match-venue">
                    <MapPin size={17} />
                    {scorecard.venue}
                </div>

                {scorecard.result && (
                    <div className="match-result-banner">
                        <Trophy size={20} />
                        <strong>{scorecard.result}</strong>
                    </div>
                )}

                {scorecard.playerOfMatchName && (
                    <div className="scorecard-player-of-match">
                        <PlayerAvatar
                            playerId={scorecard.playerOfMatchId}
                            playerName={scorecard.playerOfMatchName}
                            teamId={
                                scorecard.playerOfMatchId?.slice(0, 3)
                            }
                            imageUrl={scorecard.playerOfMatchImageUrl}
                            size={48}
                        />

                        <div>
                            <span className="eyebrow">
                                PLAYER OF THE MATCH
                            </span>
                            <h3>
                                {scorecard.playerOfMatchName}
                            </h3>
                        </div>

                        <Trophy size={24} />
                    </div>
                )}
            </section>

            {inningsList.length === 0 && (
                <section className="panel empty-state">
                    <ClipboardList size={36} />
                    <h3>Match has not started</h3>
                    <p>
                        The scorecard will become available
                        once the match begins.
                    </p>
                </section>
            )}

            {inningsList.map(innings => (
                <div
                    className="innings-section"
                    key={innings.inningsNumber}
                >
                    <InningsScorecard
                        innings={innings}
                        expanded={
                            !collapsedInnings[innings.inningsNumber]
                        }
                        onToggle={() =>
                            toggleInnings(innings.inningsNumber)
                        }
                    />

                    {!collapsedInnings[innings.inningsNumber] && (
                        <FallOfWickets
                            deliveries={deliveries}
                            inningsNumber={innings.inningsNumber}
                            totalWickets={innings.wickets}
                        />
                    )}
                </div>
            ))}
        </div>
    );
}