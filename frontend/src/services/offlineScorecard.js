const API_BASE_URL = (
    import.meta.env.VITE_API_BASE_URL ||
    "http://localhost:8080/api"
).replace(/\/+$/, "");

const STORAGE_PREFIX = "krikbuzz_offline_scorecard_";
const MAX_AGE = 7 * 24 * 60 * 60 * 1000;

export function getSavedScorecard(matchId) {
    try {
        const key = STORAGE_PREFIX + matchId;
        const saved = localStorage.getItem(key);

        if (!saved) return null;

        const snapshot = JSON.parse(saved);

        if (
            !snapshot.savedAt ||
            !snapshot.scorecard ||
            Date.now() - snapshot.savedAt > MAX_AGE
        ) {
            localStorage.removeItem(key);
            return null;
        }

        return snapshot;
    } catch {
        return null;
    }
}

export function saveScorecard(matchId, scorecard) {
    const snapshot = {
        matchId,
        scorecard,
        savedAt: Date.now()
    };

    try {
        localStorage.setItem(
            STORAGE_PREFIX + matchId,
            JSON.stringify(snapshot)
        );
    } catch (error) {
        console.warn("Unable to save scorecard:", error);
    }

    return snapshot;
}

export async function loadOfflineScorecard(matchId) {
    const saved = getSavedScorecard(matchId);

    if (!navigator.onLine) {
        if (saved) {
            return {
                ...saved,
                offline: true
            };
        }

        throw new Error(
            "No saved scorecard is available for this match."
        );
    }

    const controller = new AbortController();

    const timeout = setTimeout(() => {
        controller.abort();
    }, 5000);

    try {
        const response = await fetch(
            `${API_BASE_URL}/matches/${encodeURIComponent(matchId)}/scorecard?fresh=1`,
            {
                method: "GET",
                credentials: "omit",
                cache: "no-store",
                signal: controller.signal,
                headers: {
                    Accept: "application/json"
                }
            }
        );

        if (!response.ok) {
            throw new Error("Unable to retrieve scorecard.");
        }

        const scorecard = await response.json();

        return {
            ...saveScorecard(matchId, scorecard),
            offline: false
        };

    } catch (error) {
        if (saved) {
            return {
                ...saved,
                offline: true
            };
        }

        throw error;

    } finally {
        clearTimeout(timeout);
    }
}

export function getAllSavedScorecards() {
    const snapshots = [];

    try {
        const keys = Object.keys(localStorage).filter(
            key => key.startsWith(STORAGE_PREFIX)
        );

        for (const key of keys) {
            const matchId = key.slice(STORAGE_PREFIX.length);
            const snapshot = getSavedScorecard(matchId);

            if (snapshot) {
                snapshots.push(snapshot);
            }
        }
    } catch {
        return [];
    }

    return snapshots.sort(
        (a, b) => b.savedAt - a.savedAt
    );
}

export function removeSavedScorecard(matchId) {
    localStorage.removeItem(
        STORAGE_PREFIX + matchId
    );
}