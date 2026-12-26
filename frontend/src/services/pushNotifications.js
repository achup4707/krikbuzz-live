const API_BASE_URL = (
    import.meta.env.VITE_API_BASE_URL ||
    "http://localhost:8080/api"
).replace(/\/+$/, "");

async function pushRequest(path, token, body) {
    if (!token) {
        throw new Error("Please log in first.");
    }

    const response = await fetch(
        `${API_BASE_URL}/push${path}`,
        {
            method: body ? "POST" : "GET",
            headers: {
                Authorization: `Bearer ${token}`,
                "Content-Type": "application/json"
            },
            body: body ? JSON.stringify(body) : undefined
        }
    );

    const data = await response.json();

    if (!response.ok) {
        throw new Error(
            data.message || "Notification request failed."
        );
    }

    return data;
}

function convertVapidKey(publicKey) {
    const padding = "=".repeat(
        (4 - publicKey.length % 4) % 4
    );

    const base64 = (publicKey + padding)
        .replace(/-/g, "+")
        .replace(/_/g, "/");

    const rawData = window.atob(base64);

    return Uint8Array.from(
        rawData,
        character => character.charCodeAt(0)
    );
}

export function isPushSupported() {
    return (
        window.isSecureContext &&
        "serviceWorker" in navigator &&
        "PushManager" in window &&
        "Notification" in window
    );
}

async function getRegistration() {
    const registration =
        await navigator.serviceWorker.getRegistration();

    if (!registration?.active) {
        throw new Error(
            "Service worker is not ready. Open the production PWA."
        );
    }

    return registration;
}

export async function getBrowserSubscription() {
    if (!isPushSupported()) return null;

    const registration =
        await navigator.serviceWorker.getRegistration();

    if (!registration) return null;

    return registration.pushManager.getSubscription();
}

export async function enablePushNotifications(
    token,
    preferences
) {
    if (!isPushSupported()) {
        throw new Error(
            "Push notifications are not supported in this browser."
        );
    }

    if (!token) {
        throw new Error("Please log in first.");
    }

    const permission =
        await Notification.requestPermission();

    if (permission !== "granted") {
        throw new Error(
            "Notification permission was not granted."
        );
    }

    const registration = await getRegistration();

    const config = await pushRequest(
        "/public-key",
        token
    );

    let subscription =
        await registration.pushManager.getSubscription();

    let newlyCreated = false;

    if (!subscription) {
        subscription =
            await registration.pushManager.subscribe({
                userVisibleOnly: true,
                applicationServerKey:
                    convertVapidKey(config.publicKey)
            });

        newlyCreated = true;
    }

    const details = subscription.toJSON();

    try {
        return await pushRequest(
            "/subscribe",
            token,
            {
                endpoint: details.endpoint,
                p256dh: details.keys.p256dh,
                auth: details.keys.auth,
                wicketEnabled: preferences.wicketEnabled,
                sixEnabled: preferences.sixEnabled,
                resultEnabled: preferences.resultEnabled
            }
        );

    } catch (error) {
        if (newlyCreated) {
            await subscription.unsubscribe();
        }

        throw error;
    }
}

export async function updatePushPreferences(
    token,
    preferences
) {
    const subscription =
        await getBrowserSubscription();

    if (!subscription) {
        throw new Error(
            "Enable browser notifications first."
        );
    }

    return pushRequest(
        "/preferences",
        token,
        {
            endpoint: subscription.endpoint,
            wicketEnabled: preferences.wicketEnabled,
            sixEnabled: preferences.sixEnabled,
            resultEnabled: preferences.resultEnabled
        }
    );
}

export async function disablePushNotifications(token) {
    const subscription =
        await getBrowserSubscription();

    if (!subscription) return;

    await pushRequest(
        "/unsubscribe",
        token,
        {
            endpoint: subscription.endpoint
        }
    );

    await subscription.unsubscribe();
}