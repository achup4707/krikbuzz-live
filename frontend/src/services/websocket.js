import { Client } from "@stomp/stompjs";

const WS_URL =
    import.meta.env.VITE_WS_URL ||
    "ws://localhost:8080/ws";

const DEFAULT_SERIES_ID =
    "ind-aus-t20-2026";

export function connectWebSocket({
                                     matchId,
                                     seriesId = DEFAULT_SERIES_ID,
                                     onMatchUpdate,
                                     onChatMessage,
                                     onAiCommentary,
                                     onScorecardUpdate,
                                     onProbabilityUpdate,
                                     onMatchAnalysis,
                                     onSeriesUpdate,
                                     onSeriesAnalysis,
                                     onNotification,
                                     onConnectionChange,
                                     onError
                                 } = {}) {

    let disposed = false;

    const subscriptions = [];

    // Safe callback execution

    function notify(callback, data) {
        if (disposed) {
            return;
        }

        if (typeof callback === "function") {
            try {
                callback(data);
            } catch (error) {
                console.error(
                    "WebSocket callback failed:",
                    error
                );
            }
        }
    }

    // Create STOMP client

    const client = new Client({

        brokerURL: WS_URL,
        reconnectDelay: 5000,
        connectionTimeout: 10000,
        heartbeatIncoming: 10000,
        heartbeatOutgoing: 10000,
        debug: () => {},

        // Successful connection

        onConnect: () => {
            if (disposed) {
                return;
            }

            subscriptions.length = 0;

            if (matchId) {

                // Live match score
                subscribe(
                    `/topic/matches/${matchId}`,
                    onMatchUpdate
                );

                // Live chat
                subscribe(
                    `/topic/chat/${matchId}`,
                    onChatMessage
                );

                // AI ball commentary
                subscribe(
                    `/topic/commentary/${matchId}`,
                    onAiCommentary
                );

                // Live scorecard and players
                subscribe(
                    `/topic/scorecard/${matchId}`,
                    onScorecardUpdate
                );

                // Win probability
                subscribe(
                    `/topic/probability/${matchId}`,
                    onProbabilityUpdate
                );

                // AI match analysis
                subscribe(
                    `/topic/analysis/${matchId}`,
                    onMatchAnalysis
                );

                // Live match notifications
                subscribe(
                    `/topic/notifications/${matchId}`,
                    onNotification
                );
            }

            if (seriesId) {

                // Series updates
                subscribe(
                    `/topic/series/${seriesId}`,
                    onSeriesUpdate
                );

                // AI series analysis
                subscribe(
                    `/topic/series-analysis/${seriesId}`,
                    onSeriesAnalysis
                );
            }

            notify(onConnectionChange, true);

            console.info(
                "Krikbuzz WebSocket connected:",
                matchId || seriesId
            );
        },

        // STOMP protocol error

        onStompError: (frame) => {

            notify(onConnectionChange, false);

            notify(
                onError,
                new Error(
                    frame.headers?.message ||
                    frame.body ||
                    "WebSocket protocol error."
                )
            );
        },

        // WebSocket closed

        onWebSocketClose: () => {

            subscriptions.length = 0;

            notify(onConnectionChange, false);
        },

        // WebSocket error

        onWebSocketError: () => {

            notify(onConnectionChange, false);

            notify(
                onError,
                new Error(
                    "Unable to connect to live updates."
                )
            );
        },

        // Disconnection

        onDisconnect: () => {

            notify(onConnectionChange, false);
        }
    });

    // Subscribe to a topic

    function subscribe(destination, callback) {

        if (typeof callback !== "function") {
            return;
        }

        const subscription = client.subscribe(
            destination,

            (message) => {

                if (disposed) {
                    return;
                }

                try {
                    const data = JSON.parse(
                        message.body
                    );

                    notify(callback, data);

                } catch (error) {

                    console.error(
                        "Invalid WebSocket message:",
                        destination,
                        error
                    );

                    notify(onError, error);
                }
            }
        );

        subscriptions.push(subscription);
    }

    // Activate connection

    notify(onConnectionChange, false);

    client.activate();

    // Cleanup and disconnect

    return function disconnect() {

        if (disposed) {
            return;
        }

        disposed = true;

        if (client.connected) {

            for (const subscription of subscriptions) {

                try {
                    subscription.unsubscribe();

                } catch (error) {

                    console.warn(
                        "Subscription cleanup failed:",
                        error
                    );
                }
            }
        }

        subscriptions.length = 0;

        client.deactivate().catch((error) => {

            console.warn(
                "WebSocket disconnection failed:",
                error
            );
        });
    };
}