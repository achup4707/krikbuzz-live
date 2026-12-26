import { useState, useRef, useCallback } from "react";

import {
    DEFAULT_PREFERENCES
} from "../services/notificationPreferences";

import {
    playNotificationSound
} from "../services/notificationSound";

const MAX_NOTIFICATIONS = 50;
const MAX_SEEN_EVENTS = 500;

const EVENT_PREFERENCES = {
    WICKET: "wicketEnabled",
    SIX: "sixEnabled",
    MATCH_RESULT: "resultEnabled"
};

export default function useNotifications() {

    const [notifications, setNotifications] =
        useState([]);

    const [activeToast, setActiveToast] =
        useState(null);

    const seenEvents = useRef(new Set());

    const preferencesRef = useRef({
        ...DEFAULT_PREFERENCES
    });

    const updateNotificationPreferences = useCallback(
        preferences => {

            preferencesRef.current = {
                ...DEFAULT_PREFERENCES,
                ...preferences
            };

        }, []
    );

    const addNotification = useCallback(event => {

        if (!event?.eventId) return;

        const preferenceKey =
            EVENT_PREFERENCES[event.eventType];

        if (!preferenceKey) return;

        if (seenEvents.current.has(event.eventId)) {
            return;
        }

        seenEvents.current.add(event.eventId);

        if (seenEvents.current.size > MAX_SEEN_EVENTS) {

            const oldestEvent =
                seenEvents.current.values().next().value;

            seenEvents.current.delete(oldestEvent);
        }

        const preferences = preferencesRef.current;

        if (!preferences[preferenceKey]) {
            return;
        }

        const notification = {
            ...event,
            read: false,
            receivedAt: Date.now()
        };

        setNotifications(previous => [
            notification,
            ...previous
        ].slice(0, MAX_NOTIFICATIONS));

        setActiveToast(notification);

        if (preferences.soundEnabled) {
            try {
                playNotificationSound(event.eventType);
            } catch {
                // Audio failure must not interrupt notifications.
            }
        }

    }, []);

    const markAsRead = useCallback(eventId => {

        setNotifications(previous =>
            previous.map(notification =>
                notification.eventId === eventId
                    ? { ...notification, read: true }
                    : notification
            )
        );

    }, []);

    const markAllAsRead = useCallback(() => {

        setNotifications(previous =>
            previous.map(notification => ({
                ...notification,
                read: true
            }))
        );

    }, []);

    const clearNotifications = useCallback(() => {

        setNotifications([]);
        setActiveToast(null);

    }, []);

    const dismissToast = useCallback(() => {

        setActiveToast(null);

    }, []);

    const unreadCount = notifications.filter(
        notification => !notification.read
    ).length;

    return {
        notifications,
        activeToast,
        unreadCount,
        addNotification,
        markAsRead,
        markAllAsRead,
        clearNotifications,
        dismissToast,
        updateNotificationPreferences
    };
}