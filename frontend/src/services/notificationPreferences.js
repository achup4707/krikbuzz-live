const STORAGE_KEY = "krikbuzz_notification_preferences";

export const DEFAULT_PREFERENCES = {
    wicketEnabled: true,
    sixEnabled: true,
    resultEnabled: true,
    soundEnabled: false
};

export function getNotificationPreferences(userId) {
    try {
        const saved = localStorage.getItem(
            `${STORAGE_KEY}_${userId || "guest"}`
        );

        return {
            ...DEFAULT_PREFERENCES,
            ...(saved ? JSON.parse(saved) : {})
        };

    } catch {
        return { ...DEFAULT_PREFERENCES };
    }
}

export function saveNotificationPreferences(
    userId,
    preferences
) {
    try {
        localStorage.setItem(
            `${STORAGE_KEY}_${userId || "guest"}`,
            JSON.stringify(preferences)
        );
    } catch {
        // Local storage may be unavailable.
    }
}