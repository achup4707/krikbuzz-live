import { useState, useEffect, useCallback } from "react";

import useOnlineStatus from "./useOnlineStatus";

import {
    getSavedScorecard,
    loadOfflineScorecard
} from "../services/offlineScorecard";

export default function useOfflineScorecard(matchId) {
    const online = useOnlineStatus();

    const [snapshot, setSnapshot] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [refreshCount, setRefreshCount] = useState(0);

    const refresh = useCallback(() => {
        setRefreshCount(previous => previous + 1);
    }, []);

    useEffect(() => {
        if (!matchId) return;

        let active = true;
        let busy = false;

        const saved = getSavedScorecard(matchId);

        setSnapshot(
            saved ? { ...saved, offline: true } : null
        );

        setLoading(!saved);
        setError("");

        async function load() {
            if (busy || !active) return;

            busy = true;

            try {
                const result =
                    await loadOfflineScorecard(matchId);

                if (active) {
                    setSnapshot(result);
                    setError("");
                }

            } catch (exception) {
                if (active) {
                    setSnapshot(null);

                    setError(
                        exception.message ||
                        "Scorecard is unavailable."
                    );
                }

            } finally {
                busy = false;

                if (active) {
                    setLoading(false);
                }
            }
        }

        load();

        const interval = online
            ? setInterval(load, 5000)
            : null;

        return () => {
            active = false;

            if (interval) {
                clearInterval(interval);
            }
        };

    }, [matchId, online, refreshCount]);

    const currentSnapshot =
        snapshot?.matchId === matchId
            ? snapshot
            : null;

    return {
        scorecard: currentSnapshot?.scorecard || null,
        savedAt: currentSnapshot?.savedAt || null,
        cached: !online || Boolean(currentSnapshot?.offline),
        online,
        loading,
        error,
        refresh
    };
}