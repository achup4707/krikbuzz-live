import { clientsClaim } from "workbox-core";

import {
    precacheAndRoute,
    cleanupOutdatedCaches,
    createHandlerBoundToURL
} from "workbox-precaching";

import {
    registerRoute,
    NavigationRoute
} from "workbox-routing";

import {
    NetworkFirst,
    CacheFirst
} from "workbox-strategies";

import {
    ExpirationPlugin
} from "workbox-expiration";

import {
    CacheableResponsePlugin
} from "workbox-cacheable-response";

// Service worker activation

self.skipWaiting();

clientsClaim();

precacheAndRoute(self.__WB_MANIFEST);

cleanupOutdatedCaches();

// Application navigation

registerRoute(
    new NavigationRoute(
        createHandlerBoundToURL("index.html"),
        {
            denylist: [/^\/api\//]
        }
    )
);

// Offline scorecard caching

registerRoute(
    ({ url, request }) =>
        request.method === "GET" &&
        !request.headers.has("Authorization") &&
        !url.searchParams.has("fresh") &&
        /^\/api\/matches\/[^/]+\/(?:scorecard|innings\/[12]\/scorecard)$/
            .test(url.pathname),

    new NetworkFirst({
        cacheName: "krikbuzz-scorecards-v1",
        networkTimeoutSeconds: 4,

        plugins: [
            new CacheableResponsePlugin({
                statuses: [200]
            }),

            new ExpirationPlugin({
                maxEntries: 30,
                maxAgeSeconds: 7 * 24 * 60 * 60
            })
        ]
    })
);

// Offline schedule caching

registerRoute(
    ({ url, request }) =>
        request.method === "GET" &&
        !request.headers.has("Authorization") &&
        /^\/api\/schedule(?:\/[^/]+)?$/
            .test(url.pathname),

    new NetworkFirst({
        cacheName: "krikbuzz-schedule-v1",
        networkTimeoutSeconds: 4,

        plugins: [
            new CacheableResponsePlugin({
                statuses: [200]
            }),

            new ExpirationPlugin({
                maxEntries: 20,
                maxAgeSeconds: 7 * 24 * 60 * 60
            })
        ]
    })
);

// Player images and flags

registerRoute(
    ({ request, url }) =>
        request.destination === "image" &&
        url.origin === self.location.origin,

    new CacheFirst({
        cacheName: "krikbuzz-images-v1",

        plugins: [
            new CacheableResponsePlugin({
                statuses: [200]
            }),

            new ExpirationPlugin({
                maxEntries: 100,
                maxAgeSeconds: 30 * 24 * 60 * 60
            })
        ]
    })
);

// Supported cricket notification events

const EVENT_TYPES = new Set([
    "WICKET",
    "SIX",
    "MATCH_RESULT"
]);

const MATCH_IDS = new Set([
    "demo",
    "demo-2",
    "demo-3",
    "demo-4",
    "demo-5"
]);

function getNotificationTitle(eventType) {

    switch (eventType) {

        case "WICKET":
            return "Wicket!";

        case "SIX":
            return "Six!";

        case "MATCH_RESULT":
            return "Match Result";

        default:
            return "Krikbuzz Live";
    }
}

// Receive background push notifications

self.addEventListener("push", event => {

    event.waitUntil((async () => {

        let payload;

        try {
            payload = event.data?.json();
        } catch {
            payload = null;
        }

        if (
            !payload ||
            !EVENT_TYPES.has(payload.eventType) ||
            !MATCH_IDS.has(payload.matchId)
        ) {
            return;
        }

        const title =
            typeof payload.title === "string"
                ? payload.title.slice(0, 150)
                : getNotificationTitle(payload.eventType);

        const message =
            typeof payload.message === "string"
                ? payload.message.slice(0, 500)
                : "Open Krikbuzz Live for match updates.";

        const iconUrl = new URL(
            "icons/icon-192.png",
            self.registration.scope
        ).href;

        const options = {

            body: message,

            icon: iconUrl,

            badge: iconUrl,

            tag: String(
                payload.eventId ||
                `${payload.matchId}-${payload.eventType}-${payload.ballNumber}`
            ),

            renotify: false,

            requireInteraction: false,

            data: {
                matchId: payload.matchId,
                eventId: payload.eventId,
                eventType: payload.eventType
            },

            actions: [
                {
                    action: "view-match",
                    title: "View Match"
                }
            ]
        };

        await self.registration.showNotification(
            title,
            options
        );

    })());
});

// Open the correct match when a notification is clicked

self.addEventListener("notificationclick", event => {

    event.notification.close();

    const matchId =
        event.notification.data?.matchId;

    const targetUrl = new URL(
        self.registration.scope
    );

    if (MATCH_IDS.has(matchId)) {

        targetUrl.searchParams.set(
            "matchId",
            matchId
        );
    }

    event.waitUntil((async () => {

        const windowClients =
            await self.clients.matchAll({
                type: "window",
                includeUncontrolled: true
            });

        for (const client of windowClients) {

            if (
                client.url.startsWith(
                    self.registration.scope
                ) &&
                "focus" in client
            ) {

                try {

                    const navigatedClient =
                        await client.navigate(
                            targetUrl.href
                        );

                    if (navigatedClient) {

                        await navigatedClient.focus();

                        return;
                    }

                } catch {
                    // Open a new window if navigation fails.
                }
            }
        }

        if (self.clients.openWindow) {

            await self.clients.openWindow(
                targetUrl.href
            );
        }

    })());
});

// Service worker update messages

self.addEventListener("message", event => {

    if (event.data?.type === "SKIP_WAITING") {

        self.skipWaiting();
    }
});