import { useState, useEffect } from "react";

import {
    Bell,
    BellOff,
    Volume2,
    Target,
    Zap,
    Trophy,
    X,
    Smartphone
} from "lucide-react";

import {
    isPushSupported,
    getBrowserSubscription,
    enablePushNotifications,
    disablePushNotifications,
    updatePushPreferences
} from "../../services/pushNotifications";

import {
    getNotificationPreferences,
    saveNotificationPreferences
} from "../../services/notificationPreferences";

import {
    prepareNotificationSound,
    playNotificationSound
} from "../../services/notificationSound";

import "./NotificationSettings.css";

function PreferenceToggle({
                              icon: Icon,
                              title,
                              description,
                              checked,
                              disabled,
                              onChange
                          }) {
    return (
        <label className="notification-preference-row">

            <span className="preference-icon">
                <Icon size={21} />
            </span>

            <span className="preference-description">
                <strong>{title}</strong>
                <small>{description}</small>
            </span>

            <input
                type="checkbox"
                className="preference-switch"
                checked={checked}
                disabled={disabled}
                onChange={event =>
                    onChange(event.target.checked)
                }
            />

        </label>
    );
}

export default function NotificationSettings({
                                                 user,
                                                 token,
                                                 onClose,
                                                 onNavigate,
                                                 onPreferencesChange
                                             }) {

    const [preferences, setPreferences] = useState(
        () => getNotificationPreferences(user?.id)
    );

    const [pushEnabled, setPushEnabled] =
        useState(false);

    const [busy, setBusy] = useState(false);
    const [checking, setChecking] = useState(true);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    const supported = isPushSupported();

    useEffect(() => {

        let active = true;

        async function checkSubscription() {
            try {
                const subscription =
                    await getBrowserSubscription();

                if (active) {
                    setPushEnabled(Boolean(subscription));
                }

            } catch {
                if (active) {
                    setPushEnabled(false);
                }

            } finally {
                if (active) {
                    setChecking(false);
                }
            }
        }

        checkSubscription();

        return () => {
            active = false;
        };

    }, []);

    function savePreferences(next) {

        setPreferences(next);

        saveNotificationPreferences(
            user?.id,
            next
        );

        onPreferencesChange?.(next);
    }

    async function changePreference(key, value) {

        setError("");
        setMessage("");

        const next = {
            ...preferences,
            [key]: value
        };

        setBusy(true);

        try {
            if (key === "soundEnabled") {

                if (value) {
                    const ready =
                        await prepareNotificationSound();

                    if (!ready) {
                        throw new Error(
                            "Audio is unavailable in this browser."
                        );
                    }

                    playNotificationSound("SIX");
                }

            } else if (pushEnabled && token) {

                await updatePushPreferences(
                    token,
                    next
                );
            }

            savePreferences(next);

            setMessage("Preferences saved.");

        } catch (exception) {

            setError(exception.message);

        } finally {
            setBusy(false);
        }
    }

    async function togglePush() {

        if (!user || !token) {
            onNavigate?.("login");
            return;
        }

        setBusy(true);
        setError("");
        setMessage("");

        try {
            if (pushEnabled) {

                await disablePushNotifications(token);

                setPushEnabled(false);

                setMessage(
                    "Browser notifications disabled."
                );

            } else {

                await enablePushNotifications(
                    token,
                    preferences
                );

                setPushEnabled(true);

                setMessage(
                    "Browser notifications enabled."
                );
            }

        } catch (exception) {

            setError(exception.message);

        } finally {
            setBusy(false);
        }
    }

    return (
        <section className="panel notification-preferences-panel">

            <div className="preferences-header">

                <div>
                    <h3>Notification Preferences</h3>

                    <p>
                        Choose how you receive cricket alerts.
                    </p>
                </div>

                <button
                    type="button"
                    className="notification-icon-button"
                    aria-label="Close preferences"
                    onClick={onClose}
                >
                    <X size={21} />
                </button>

            </div>

            <div className="browser-push-card">

                <div className="browser-push-icon">
                    <Smartphone size={26} />
                </div>

                <div className="browser-push-description">

                    <strong>Browser Push Notifications</strong>

                    <p>
                        Receive match alerts even when
                        Krikbuzz Live is not open.
                    </p>

                    <span className={
                              pushEnabled
                                  ? "push-status enabled"
                                  : "push-status"
                          }>
                        {checking
                            ? "Checking..."
                            : pushEnabled
                                ? "Browser subscription found"
                                : "Disabled"}
                    </span>

                </div>

                <button
                    type="button"
                    className={
                        pushEnabled
                            ? "secondary-button"
                            : "primary-button"
                    }
                    disabled={
                        busy ||
                        checking ||
                        !supported
                    }
                    onClick={togglePush}
                >
                    {pushEnabled
                        ? <BellOff size={17} />
                        : <Bell size={17} />}

                    {busy
                        ? "Please wait..."
                        : !user
                            ? "Login"
                            : pushEnabled
                                ? "Disable"
                                : "Enable"}
                </button>

            </div>

            {!supported && (
                <p className="preference-warning">
                    Browser push notifications are not
                    supported in this environment.
                </p>
            )}

            {!user && (
                <p className="table-note">
                    Log in to enable background browser
                    notifications.
                </p>
            )}

            <div className="preference-section-title">
                Match alert types
            </div>

            <PreferenceToggle
                icon={Target}
                title="Wicket Alerts"
                description="Receive alerts when a batter is dismissed."
                checked={preferences.wicketEnabled}
                disabled={busy}
                onChange={value =>
                    changePreference("wicketEnabled", value)
                }
            />

            <PreferenceToggle
                icon={Zap}
                title="Six Alerts"
                description="Receive alerts when a batter hits a six."
                checked={preferences.sixEnabled}
                disabled={busy}
                onChange={value =>
                    changePreference("sixEnabled", value)
                }
            />

            <PreferenceToggle
                icon={Trophy}
                title="Match Result Alerts"
                description="Receive the final result of a match."
                checked={preferences.resultEnabled}
                disabled={busy}
                onChange={value =>
                    changePreference("resultEnabled", value)
                }
            />

            <div className="preference-section-title">
                Audio
            </div>

            <PreferenceToggle
                icon={Volume2}
                title="Notification Sounds"
                description="Play a short sound for in-app match alerts."
                checked={preferences.soundEnabled}
                disabled={busy}
                onChange={value =>
                    changePreference("soundEnabled", value)
                }
            />

            {error && (
                <div
                    className="preference-error"
                    role="alert"
                >
                    {error}
                </div>
            )}

            {message && (
                <div
                    className="preference-success"
                    role="status"
                >
                    {message}
                </div>
            )}

        </section>
    );
}