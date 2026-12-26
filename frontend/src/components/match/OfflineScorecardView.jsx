import useOfflineScorecard from "../../hooks/useOfflineScorecard";
import OfflineBanner from "../layout/OfflineBanner";
import ScorecardView from "./ScorecardView";

export default function OfflineScorecardView({
                                                 matchId,
                                                 deliveries = []
                                             }) {
    const {
        scorecard,
        savedAt,
        cached,
        loading,
        error,
        refresh
    } = useOfflineScorecard(matchId);

    return (
        <div className="offline-scorecard-view">

            <OfflineBanner
                savedAt={savedAt}
                cached={cached}
            />

            <ScorecardView
                scorecard={scorecard}
                deliveries={cached ? [] : deliveries}
                loading={loading}
                error={error}
                onRetry={refresh}
            />

        </div>
    );
}