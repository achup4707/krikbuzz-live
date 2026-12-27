import {
    useState,
    useEffect,
    useCallback,
    useRef
} from "react";

import * as api from "../services/api";
import { connectWebSocket } from "../services/websocket";
import useNotifications from "./useNotifications";

function mergeItems(previous = [], incoming = [], key = "id") {
    const map = new Map(
        previous.map(item => [item[key], item])
    );

    incoming.forEach(item => {
        const existing = map.get(item[key]) || {};

        map.set(item[key], {
            ...existing,
            ...item,
            ...(existing.aiCommentary && !item.aiCommentary
                ? { aiCommentary: existing.aiCommentary }
                : {})
        });
    });

    return [...map.values()];
}

function initialMatchData() {
    return {
        match: null,
        scorecard: null,
        deliveries: [],
        probability: null,
        probabilityHistory: null,
        analyses: [],
        playerOfMatch: null,
        predictionStatus: null,
        messages: []
    };
}

function initialSeriesData() {
    return {
        series: null,
        fixtures: [],
        squads: [],
        standings: [],
        battingStats: [],
        bowlingStats: [],
        seriesAnalysis: null,
        leaderboard: []
    };
}

export default function useDashboardData(
    matchId,
    token,
    SERIES_ID = "ind-aus-t20-2026"
) {

    const notificationData = useNotifications();
    const { addNotification } = notificationData;

    const [matchState, setMatchState] = useState({
        matchId,
        token,
        data: initialMatchData()
    });

    const [seriesData, setSeriesData] = useState(
        initialSeriesData
    );

    const [fanState, setFanState] = useState({
        token,
        predictions: [],
        badges: null
    });

    const [connected, setConnected] = useState(false);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const generation = useRef(0);
    const pendingCommentary = useRef(new Map());
    const matchBusy = useRef(null);
    const seriesBusy = useRef(null);
    const fanBusy = useRef(null);

    // Reset statistics when the series changes

    useEffect(() => {
        setSeriesData(previous => ({
            ...previous,
            series: null,
            fixtures: [],
            standings: [],
            battingStats: [],
            bowlingStats: [],
            seriesAnalysis: null
        }));
    }, [SERIES_ID]);

    // Update match state

    const updateMatch = useCallback((updater) => {
        setMatchState(previous => ({
            matchId,
            token,
            data: updater(
                previous.matchId === matchId &&
                previous.token === token
                    ? previous.data
                    : initialMatchData()
            )
        }));
    }, [matchId, token]);

    // Refresh match data

    const refreshMatch = useCallback(async () => {

        if (!matchId) return;

        const current = generation.current;

        if (matchBusy.current === current) return;

        matchBusy.current = current;

        try {
            const requests = {
                match: api.getLiveMatch(matchId),
                scorecard: api.getMatchScorecard(matchId),
                deliveries: api.getMatchHistory(matchId),
                probability: api.getWinProbability(matchId),
                probabilityHistory:
                    api.getWinProbabilityHistory(matchId),
                analyses: api.getMatchAnalysis(matchId),
                playerOfMatch: api.getPlayerOfMatch(matchId),
                predictionStatus:
                    api.getPredictionStatus(matchId, token),
                messages: api.getChatHistory(matchId)
            };

            const keys = Object.keys(requests);

            const results = await Promise.allSettled(
                Object.values(requests)
            );

            if (generation.current !== current) return;

            const received = {};

            results.forEach((result, index) => {
                if (result.status === "fulfilled") {
                    received[keys[index]] = result.value;
                }
            });

            updateMatch(previous => {

                const next = { ...previous, ...received };

                if (
                    previous.match &&
                    received.match &&
                    previous.match.totalDeliveries >
                    received.match.totalDeliveries
                ) {
                    next.match = previous.match;
                }

                if (
                    previous.scorecard &&
                    received.scorecard &&
                    previous.scorecard.totalDeliveries >
                    received.scorecard.totalDeliveries
                ) {
                    next.scorecard = previous.scorecard;
                }

                if (
                    previous.probability &&
                    received.probability &&
                    previous.probability.totalDeliveries >
                    received.probability.totalDeliveries
                ) {
                    next.probability = previous.probability;
                }

                next.deliveries = mergeItems(
                    previous.deliveries,
                    received.deliveries || [],
                    "ballNumber"
                ).map(delivery => ({
                    ...delivery,
                    aiCommentary:
                        pendingCommentary.current.get(
                            delivery.ballNumber
                        ) || delivery.aiCommentary
                })).sort((a, b) =>
                    a.ballNumber - b.ballNumber
                );

                next.messages = mergeItems(
                    previous.messages,
                    received.messages || []
                ).sort((a, b) => a.id - b.id).slice(-50);

                next.analyses = mergeItems(
                    previous.analyses,
                    received.analyses || []
                );

                return next;
            });

            const failed = results.find(
                result => result.status === "rejected"
            );

            setError(failed
                ? failed.reason?.message ||
                "Some match data could not be loaded"
                : null);

        } finally {

            if (matchBusy.current === current) {
                matchBusy.current = null;
            }

            if (generation.current === current) {
                setLoading(false);
            }
        }

    }, [matchId, token, updateMatch]);

    // Refresh current series data

    const refreshSeries = useCallback(async () => {

        if (!SERIES_ID) return;

        const current = generation.current;

        if (seriesBusy.current === current) return;

        seriesBusy.current = current;

        try {
            const requests = {
                series: api.getSeries(SERIES_ID),
                fixtures: api.getSeriesFixtures(SERIES_ID),
                squads: api.getAllTeamSquads(),
                standings: api.getSeriesStandings(SERIES_ID),
                battingStats: api.getSeriesBattingStats(SERIES_ID),
                bowlingStats: api.getSeriesBowlingStats(SERIES_ID),
                seriesAnalysis: api.getSeriesAnalysis(SERIES_ID),
                leaderboard: api.getLeaderboard()
            };

            const keys = Object.keys(requests);

            const results = await Promise.allSettled(
                Object.values(requests)
            );

            if (generation.current !== current) return;

            const received = {};

            results.forEach((result, index) => {
                if (result.status === "fulfilled") {
                    received[keys[index]] = result.value;
                }
            });

            setSeriesData(previous => ({
                ...previous,
                ...received
            }));

        } finally {

            if (seriesBusy.current === current) {
                seriesBusy.current = null;
            }
        }

    }, [SERIES_ID]);

    // Refresh predictions and badges

    const refreshFan = useCallback(async () => {

        if (!token) return;

        const current = generation.current;

        if (fanBusy.current === current) return;

        fanBusy.current = current;

        try {

            const [predictions, badges] =
                await Promise.allSettled([
                    api.getMyPredictions(token),
                    api.getMyBadges(token)
                ]);

            if (generation.current !== current) return;

            setFanState(previous => ({
                token,
                predictions:
                    predictions.status === "fulfilled"
                        ? predictions.value
                        : previous.token === token
                            ? previous.predictions : [],
                badges:
                    badges.status === "fulfilled"
                        ? badges.value
                        : previous.token === token
                            ? previous.badges : null
            }));

        } finally {

            if (fanBusy.current === current) {
                fanBusy.current = null;
            }
        }

    }, [token]);

    // Add live chat message

    const addChatMessage = useCallback(message => {

        if (!message || message.matchId !== matchId) return;

        updateMatch(previous => ({
            ...previous,
            messages: mergeItems(
                previous.messages, [message]
            ).sort((a, b) => a.id - b.id).slice(-50)
        }));

    }, [matchId, updateMatch]);

    // Refresh all dashboard data

    const refreshAll = useCallback(() => {
        refreshMatch();
        refreshSeries();
        refreshFan();
    }, [refreshMatch, refreshSeries, refreshFan]);

    // WebSocket connection and automatic refresh

    useEffect(() => {

        const current = ++generation.current;

        pendingCommentary.current.clear();

        setLoading(true);
        setError(null);
        setConnected(false);

        setMatchState({
            matchId,
            token,
            data: initialMatchData()
        });

        const active = () => generation.current === current;

        refreshAll();

        const disconnect = connectWebSocket({

            matchId,
            seriesId: SERIES_ID,

            // Connection status

            onConnectionChange: value => {

                if (!active()) return;

                setConnected(value);

                if (value) refreshAll();
            },

            // Live match updates

            onMatchUpdate: update => {

                if (!active() || update.matchId !== matchId) {
                    return;
                }

                const delivery = {
                    ballNumber: update.ballNumber,
                    inningsNumber: update.inningsNumber,
                    inningsBallNumber: update.inningsBallNumber,
                    overNumber: update.overNumber,
                    batterId: update.batterId,
                    batterName: update.batterName,
                    bowlerId: update.bowlerId,
                    bowlerName: update.bowlerName,
                    runs: update.ballRuns,
                    wicket: update.wicket,
                    outcome: update.outcome,
                    commentary: update.commentary,
                    totalRuns: update.deliveryTotalRuns,
                    totalWickets: update.deliveryTotalWickets,
                    dismissedPlayerName: update.dismissedPlayerName,
                    timestamp: update.timestamp,
                    aiCommentary: pendingCommentary.current.get(
                        update.ballNumber
                    )
                };

                updateMatch(previous => ({
                    ...previous,
                    deliveries: mergeItems(
                        previous.deliveries,
                        [delivery],
                        "ballNumber"
                    )
                }));

                refreshMatch();
                refreshFan();

                if (update.inningsCompleted ||
                    update.matchCompleted) {

                    refreshSeries();
                }
            },

            // Live scorecard updates

            onScorecardUpdate: match => {

                if (!active() || match.matchId !== matchId) {
                    return;
                }

                updateMatch(previous => ({
                    ...previous,
                    match:
                        !previous.match ||
                        match.totalDeliveries >=
                        previous.match.totalDeliveries
                            ? match : previous.match
                }));
            },

            // AI commentary

            onAiCommentary: update => {

                if (!active() || update.matchId !== matchId) {
                    return;
                }

                pendingCommentary.current.set(
                    update.ballNumber,
                    update.commentary
                );

                updateMatch(previous => ({
                    ...previous,
                    deliveries: previous.deliveries.map(item =>
                        item.ballNumber === update.ballNumber
                            ? {
                                ...item,
                                aiCommentary: update.commentary
                            }
                            : item
                    )
                }));
            },

            // Live chat

            onChatMessage: message => {

                if (active()) addChatMessage(message);
            },

            // Win probability

            onProbabilityUpdate: probability => {

                if (!active() ||
                    probability.matchId !== matchId) {
                    return;
                }

                updateMatch(previous => ({
                    ...previous,
                    probability:
                        !previous.probability ||
                        probability.totalDeliveries >=
                        previous.probability.totalDeliveries
                            ? probability
                            : previous.probability
                }));
            },

            // AI match analysis

            onMatchAnalysis: analysis => {

                if (!active() || analysis.matchId !== matchId) {
                    return;
                }

                updateMatch(previous => ({
                    ...previous,
                    analyses: mergeItems(
                        previous.analyses,
                        [analysis]
                    )
                }));

                refreshMatch();
                refreshSeries();
            },

            // Series updates

            onSeriesUpdate: () => {

                if (active()) refreshSeries();
            },

            // AI series analysis

            onSeriesAnalysis: analysis => {

                if (!active()) return;

                if (
                    analysis.seriesId &&
                    analysis.seriesId !== SERIES_ID
                ) return;

                setSeriesData(previous => ({
                    ...previous,
                    seriesAnalysis: analysis
                }));

                refreshSeries();
            },

            // Live match notifications

            onNotification: notification => {

                if (!active() ||
                    !notification ||
                    notification.matchId !== matchId) {
                    return;
                }

                addNotification(notification);
            }
        });

        // Automatic REST API refresh

        const matchTimer = setInterval(refreshMatch, 5000);
        const seriesTimer = setInterval(refreshSeries, 10000);
        const fanTimer = setInterval(refreshFan, 5000);

        // Cleanup old WebSocket connection and timers

        return () => {

            generation.current++;

            clearInterval(matchTimer);
            clearInterval(seriesTimer);
            clearInterval(fanTimer);

            disconnect?.();
        };

    }, [
        matchId,
        token,
        SERIES_ID,
        refreshAll,
        refreshMatch,
        refreshSeries,
        refreshFan,
        updateMatch,
        addChatMessage,
        addNotification
    ]);

    const currentMatchData =
        matchState.matchId === matchId &&
        matchState.token === token
            ? matchState.data
            : initialMatchData();

    return {
        ...currentMatchData,
        ...seriesData,

        predictions:
            fanState.token === token ? fanState.predictions : [],

        badges:
            fanState.token === token ? fanState.badges : null,

        connected,
        loading,
        error,

        refreshAll,
        refreshMatch,
        refreshSeries,
        refreshFan,
        addChatMessage,

        // Notification data and controls

        ...notificationData
    };
}