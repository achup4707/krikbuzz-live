import { useState, useEffect } from "react";

import useDashboardData from "../hooks/useDashboardData.js";
import useMatchDiscovery from "../hooks/useMatchDiscovery.js";
import useOfflineScorecard from "../hooks/useOfflineScorecard";

import { getAllSavedScorecards } from "../services/offlineScorecard";
import { getNotificationPreferences } from "../services/notificationPreferences";
import { prepareNotificationSound } from "../services/notificationSound";

import DashboardLayout from "../components/layout/DashboardLayout";
import OfflineBanner from "../components/layout/OfflineBanner";
import NotificationSettings from "../components/notifications/NotificationSettings";

// Match components
import LiveMatchView from "../components/match/LiveMatchView";
import ScorecardView from "../components/match/ScorecardView";

// Player components
import SquadsView from "../components/players/SquadsView";

// Series components
import SeriesStatisticsView from "../components/series/SeriesStatisticsView";
import ScheduleView from "../components/series/ScheduleView";

// Analysis components
import WinProbabilityCard from "../components/analysis/WinProbabilityCard";
import WinProbabilityView from "../components/analysis/WinProbabilityView";
import LatestAnalysis from "../components/analysis/LatestAnalysis";
import MatchAnalysisView from "../components/analysis/MatchAnalysisView";
import PlayerOfMatch from "../components/analysis/PlayerOfMatch";

// Fan components
import PredictionsView from "../components/fan/PredictionsView";
import LeaderboardView from "../components/fan/LeaderboardView";
import LiveChatView from "../components/fan/LiveChatView";
import AskKrikbuzzView from "../components/fan/AskKrikbuzzView";
import AchievementsView from "../components/fan/AchievementsView";

function isValidMatchId(matchId) {

    if (typeof matchId !== "string") return false;

    return /^demo(?:-[2-5]|-[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}-[1-5])?$/.test(
        matchId
    );
}

function getMatchId(fixture) {
    return fixture?.matchId || fixture?.id;
}

function getInitialMatchId() {

    const params = new URLSearchParams(
        window.location.search
    );

    const requestedMatchId = params.get("matchId");

    if (isValidMatchId(requestedMatchId)) {
        return requestedMatchId;
    }

    try {

        const savedMatchId = localStorage.getItem(
            "krikbuzz_selected_match"
        );

        return isValidMatchId(savedMatchId)
            ? savedMatchId
            : "demo";

    } catch {
        return "demo";
    }
}

function buildRollingFixtures(fixtures, currentSeriesId) {

    const completedByNumber = new Map();

    const completedMatches = fixtures
        .filter(match => match.status === "COMPLETED")
        .sort((a, b) =>
            new Date(a.completedAt || a.scheduledAt || 0) -
            new Date(b.completedAt || b.scheduledAt || 0)
        );

    completedMatches.forEach(match => {

        const key = match.matchNumber || getMatchId(match);

        completedByNumber.set(key, match);
    });

    const activeFixtures = fixtures.filter(match =>
        match.status === "LIVE" ||
        (
            match.status === "UPCOMING" &&
            match.seriesId === currentSeriesId
        )
    );

    return [
        ...completedByNumber.values(),
        ...activeFixtures
    ].sort((a, b) => {

        const order = {
            LIVE: 0,
            UPCOMING: 1,
            COMPLETED: 2
        };

        return (
            (order[a.status] ?? 3) -
            (order[b.status] ?? 3) ||
            (a.matchNumber || 0) -
            (b.matchNumber || 0)
        );
    });
}

export default function Dashboard({
                                      user,
                                      token,
                                      onNavigate,
                                      onLogout
                                  }) {

    const [activePage, setActivePage] = useState("live");

    const [notificationSettingsOpen, setNotificationSettingsOpen] =
        useState(false);

    const [preferences, setPreferences] = useState(
        () => getNotificationPreferences(user?.id)
    );

    const [selectedMatchId, setSelectedMatchId] =
        useState(getInitialMatchId);

    const [autoFollowLive, setAutoFollowLive] = useState(() => {

        const params = new URLSearchParams(
            window.location.search
        );

        return !isValidMatchId(params.get("matchId"));
    });

    // Discover current live match and series

    const discovery = useMatchDiscovery();

    const data = useDashboardData(
        selectedMatchId,
        token,
        discovery.seriesId
    );

    const {
        updateNotificationPreferences
    } = data;

    const offline = useOfflineScorecard(selectedMatchId);

    const offlineMode =
        !offline.online ||
        (offline.cached && !data.connected);

    const currentPage = offlineMode
        ? "scorecard"
        : activePage;

    const savedScorecards = getAllSavedScorecards();

    // Build rolling match schedule

    const fixtures = discovery.fixtures.length > 0
        ? buildRollingFixtures(
            discovery.fixtures,
            discovery.seriesId
        )
        : data.fixtures;

    // Automatically follow the current live match

    useEffect(() => {

        if (!offline.online) return;

        if (discovery.fixtures.length === 0) return;

        const selectedMatchExists = discovery.fixtures.some(
            fixture => getMatchId(fixture) === selectedMatchId
        );

        if (!autoFollowLive && selectedMatchExists) {
            return;
        }

        const nextMatchId =
            discovery.liveMatchId ||
            discovery.latestMatchId;

        if (
            isValidMatchId(nextMatchId) &&
            nextMatchId !== selectedMatchId
        ) {
            setSelectedMatchId(nextMatchId);
        }

    }, [
        discovery.fixtures,
        discovery.liveMatchId,
        discovery.latestMatchId,
        selectedMatchId,
        autoFollowLive,
        offline.online
    ]);

    // Save selected match

    useEffect(() => {

        try {

            localStorage.setItem(
                "krikbuzz_selected_match",
                selectedMatchId
            );

        } catch {
            // Local storage may be unavailable.
        }

    }, [selectedMatchId]);

    // Remove notification navigation parameter

    useEffect(() => {

        const url = new URL(window.location.href);

        if (url.searchParams.has("matchId")) {

            url.searchParams.delete("matchId");

            window.history.replaceState(
                window.history.state,
                "",
                url.href
            );
        }

    }, []);

    // Apply notification preferences

    useEffect(() => {

        updateNotificationPreferences(preferences);

    }, [
        preferences,
        updateNotificationPreferences
    ]);

    // Prepare notification sounds

    useEffect(() => {

        if (!preferences.soundEnabled) return;

        function unlockAudio() {
            prepareNotificationSound();
        }

        window.addEventListener(
            "pointerdown",
            unlockAudio
        );

        window.addEventListener(
            "keydown",
            unlockAudio
        );

        return () => {

            window.removeEventListener(
                "pointerdown",
                unlockAudio
            );

            window.removeEventListener(
                "keydown",
                unlockAudio
            );
        };

    }, [preferences.soundEnabled]);

    const latestAnalysis = [...data.analyses].sort(
        (a, b) =>
            b.ballNumber - a.ballNumber ||
            new Date(b.createdAt || 0).getTime() -
            new Date(a.createdAt || 0).getTime()
    )[0];

    // Dashboard navigation

    function navigate(page) {

        if (offlineMode) {
            setActivePage("scorecard");
            return;
        }

        if (page === "login" || page === "register") {
            onNavigate?.(page);
            return;
        }

        if (page === "live") {

            setAutoFollowLive(true);

            const liveMatchId =
                discovery.liveMatchId ||
                discovery.latestMatchId;

            if (isValidMatchId(liveMatchId)) {
                setSelectedMatchId(liveMatchId);
            }
        }

        setActivePage(page);

        window.scrollTo({
            top: 0,
            behavior: "auto"
        });
    }

    // Manual match selection

    function selectMatch(matchId) {

        if (!isValidMatchId(matchId)) return;

        setAutoFollowLive(
            matchId === discovery.liveMatchId
        );

        setSelectedMatchId(matchId);

        setActivePage(
            offlineMode ? "scorecard" : "live"
        );

        window.scrollTo({
            top: 0,
            behavior: "auto"
        });
    }

    function viewScorecard(matchId) {

        if (!isValidMatchId(matchId)) return;

        setAutoFollowLive(false);
        setSelectedMatchId(matchId);

        navigate("scorecard");
    }

    // Notification settings

    function openNotificationSettings() {

        if (offlineMode) return;

        setNotificationSettingsOpen(true);

        window.scrollTo({
            top: 0,
            behavior: "auto"
        });
    }

    function closeNotificationSettings() {
        setNotificationSettingsOpen(false);
    }

    function handlePreferencesChange(nextPreferences) {

        setPreferences(nextPreferences);

        updateNotificationPreferences(nextPreferences);
    }

    // Offline scorecard

    function renderOfflineScorecard() {

        return (
            <div className="offline-scorecard-view">

                <OfflineBanner
                    savedAt={offline.savedAt}
                    cached={true}
                />

                <section className="panel offline-match-selector">

                    <h3>Saved Scorecards</h3>

                    <p className="table-note">
                        Select a previously downloaded match.
                        Saved scorecards are retained for seven days.
                    </p>

                    {savedScorecards.length > 0 ? (

                        <div className="offline-match-options">

                            {savedScorecards.map(snapshot => (

                                <button
                                    key={snapshot.matchId}
                                    type="button"
                                    className={
                                        `secondary-button ${
                                            selectedMatchId === snapshot.matchId
                                                ? "saved-match-active"
                                                : ""
                                        }`
                                    }
                                    onClick={() => {

                                        setAutoFollowLive(false);

                                        setSelectedMatchId(
                                            snapshot.matchId
                                        );
                                    }}
                                >
                                    Match {
                                    snapshot.scorecard.matchNumber ||
                                    snapshot.matchId
                                }

                                    {" — "}

                                    {
                                        snapshot.scorecard.team1ShortName ||
                                        "IND"
                                    }

                                    {" vs "}

                                    {
                                        snapshot.scorecard.team2ShortName ||
                                        "AUS"
                                    }

                                </button>
                            ))}

                        </div>

                    ) : (

                        <p className="table-note">
                            No saved scorecards are available.
                            Connect to the server to download one.
                        </p>

                    )}

                    <button
                        type="button"
                        className="secondary-button"
                        onClick={() => {
                            offline.refresh();
                            data.refreshAll();
                        }}
                    >
                        Retry Connection
                    </button>

                </section>

                <ScorecardView
                    key={selectedMatchId}
                    scorecard={offline.scorecard}
                    deliveries={[]}
                    loading={offline.loading}
                    error={offline.error}
                    onRetry={offline.refresh}
                />

            </div>
        );
    }

    // Render dashboard pages

    function renderPage() {

        if (offlineMode) {
            return renderOfflineScorecard();
        }

        switch (currentPage) {

            case "live":

                return (
                    <LiveMatchView
                        key={selectedMatchId}
                        match={data.match}
                        deliveries={data.deliveries}
                        loading={data.loading}
                        error={data.error}
                        onRetry={data.refreshAll}
                    >

                        <WinProbabilityCard
                            probability={data.probability}
                        />

                        <LatestAnalysis
                            analysis={latestAnalysis}
                            onViewAnalysis={() =>
                                navigate("analysis")
                            }
                        />

                        {data.match?.status === "COMPLETED" && (

                            <PlayerOfMatch
                                player={data.playerOfMatch}
                                matchStatus={data.match.status}
                            />

                        )}

                    </LiveMatchView>
                );

            case "scorecard":

                return (
                    <>
                        <OfflineBanner
                            savedAt={offline.savedAt}
                            cached={offline.cached}
                        />

                        <ScorecardView
                            key={selectedMatchId}
                            scorecard={offline.scorecard}
                            deliveries={
                                offline.cached
                                    ? []
                                    : data.deliveries
                            }
                            loading={offline.loading}
                            error={offline.error}
                            onRetry={offline.refresh}
                        />
                    </>
                );

            case "squads":

                return (
                    <SquadsView
                        squads={data.squads}
                        battingStats={data.battingStats}
                        bowlingStats={data.bowlingStats}
                        loading={data.loading}
                        error={data.error}
                        onRetry={data.refreshSeries}
                    />
                );

            case "series":

                return (
                    <SeriesStatisticsView
                        series={data.series}
                        standings={data.standings}
                        battingStats={data.battingStats}
                        bowlingStats={data.bowlingStats}
                        seriesAnalysis={data.seriesAnalysis}
                        loading={data.loading}
                        error={data.error}
                        onRetry={data.refreshSeries}
                    />
                );

            case "schedule":

                return (
                    <ScheduleView
                        fixtures={fixtures}
                        selectedMatchId={selectedMatchId}
                        loading={data.loading}
                        error={data.error}
                        onRetry={data.refreshSeries}
                        onSelectMatch={selectMatch}
                        onViewScorecard={viewScorecard}
                    />
                );

            case "probability":

                return (
                    <WinProbabilityView
                        key={selectedMatchId}
                        probability={data.probability}
                        history={data.probabilityHistory}
                        loading={data.loading}
                        error={data.error}
                        onRetry={data.refreshMatch}
                    />
                );

            case "analysis":

                return (
                    <MatchAnalysisView
                        key={selectedMatchId}
                        match={data.match}
                        analyses={data.analyses}
                        playerOfMatch={data.playerOfMatch}
                        loading={data.loading}
                        error={data.error}
                        onRetry={data.refreshMatch}
                    />
                );

            case "predictions":

                return (
                    <PredictionsView
                        key={`${selectedMatchId}-${user?.id || "guest"}`}
                        user={user}
                        token={token}
                        match={data.match}
                        predictionStatus={data.predictionStatus}
                        predictions={data.predictions}
                        onNavigate={navigate}
                        onRefresh={data.refreshAll}
                    />
                );

            case "leaderboard":

                return (
                    <LeaderboardView
                        entries={data.leaderboard}
                        user={user}
                        onRefresh={data.refreshSeries}
                    />
                );

            case "chat":

                return (
                    <LiveChatView
                        key={`${selectedMatchId}-${user?.id || "guest"}`}
                        user={user}
                        token={token}
                        matchId={selectedMatchId}
                        messages={data.messages}
                        connected={data.connected}
                        onNavigate={navigate}
                        onMessageSent={data.addChatMessage}
                    />
                );

            case "ask":

                return (
                    <AskKrikbuzzView
                        key={`${selectedMatchId}-${user?.id || "guest"}`}
                        user={user}
                        token={token}
                        matchId={selectedMatchId}
                        onNavigate={navigate}
                    />
                );

            case "badges":

                return (
                    <AchievementsView
                        key={user?.id || "guest"}
                        user={user}
                        summary={data.badges}
                        loading={data.loading}
                        error={data.error}
                        onRetry={data.refreshFan}
                        onNavigate={navigate}
                    />
                );

            default:

                return (
                    <section className="panel empty-state">

                        <h2>Page not found</h2>

                        <button
                            className="primary-button"
                            onClick={() => navigate("live")}
                        >
                            Return to Live Match
                        </button>

                    </section>
                );
        }
    }

    return (

        <DashboardLayout
            user={user}
            connected={!offlineMode && data.connected}
            activePage={currentPage}
            fixtures={offlineMode ? [] : fixtures}
            selectedMatchId={selectedMatchId}
            onSelectMatch={selectMatch}
            onNavigate={navigate}
            onLogout={onLogout}

            notifications={data.notifications}
            unreadCount={data.unreadCount}

            activeToast={
                offlineMode ? null : data.activeToast
            }

            onMarkAsRead={data.markAsRead}
            onMarkAllAsRead={data.markAllAsRead}
            onClearNotifications={data.clearNotifications}
            onDismissToast={data.dismissToast}

            onOpenNotificationSettings={
                openNotificationSettings
            }
        >

            {notificationSettingsOpen && !offlineMode && (

                <NotificationSettings
                    key={user?.id || "guest"}
                    user={user}
                    token={token}
                    onClose={closeNotificationSettings}
                    onNavigate={navigate}
                    onPreferencesChange={
                        handlePreferencesChange
                    }
                />

            )}

            {renderPage()}

        </DashboardLayout>
    );
}