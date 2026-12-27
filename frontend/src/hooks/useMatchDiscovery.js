import { useState, useEffect } from "react";
import { getSchedule, getAllSeries } from "../services/api";

export default function useMatchDiscovery() {

    const [discovery, setDiscovery] = useState({
        fixtures: [],
        liveMatchId: null,
        latestMatchId: null,
        seriesId: "ind-aus-t20-2026"
    });

    useEffect(() => {

        let active = true;
        let busy = false;

        async function discoverMatches() {

            if (busy || !navigator.onLine) return;

            busy = true;

            try {

                const [fixtures, seriesList] = await Promise.all([
                    getSchedule(),
                    getAllSeries()
                ]);

                if (!active) return;

                const liveMatch = fixtures.find(
                    match => match.status === "LIVE"
                );

                const upcomingMatches = fixtures
                    .filter(match => match.status === "UPCOMING")
                    .sort((a, b) =>
                        new Date(a.scheduledAt) -
                        new Date(b.scheduledAt)
                    );

                const completedMatches = fixtures
                    .filter(match => match.status === "COMPLETED")
                    .sort((a, b) =>
                        new Date(b.completedAt || b.scheduledAt) -
                        new Date(a.completedAt || a.scheduledAt)
                    );

                const latestMatch =
                    liveMatch ||
                    completedMatches[0] ||
                    upcomingMatches[0];

                const currentSeries =
                    seriesList.find(series =>
                        series.id === liveMatch?.seriesId
                    ) ||
                    seriesList.find(series =>
                        series.status === "LIVE"
                    ) ||
                    seriesList.find(series =>
                        series.status === "UPCOMING"
                    ) ||
                    seriesList.find(series =>
                        series.id === latestMatch?.seriesId
                    ) ||
                    seriesList[0];

                setDiscovery({
                    fixtures,
                    liveMatchId:
                        liveMatch?.matchId || liveMatch?.id || null,
                    latestMatchId:
                        latestMatch?.matchId || latestMatch?.id || null,
                    seriesId:
                        currentSeries?.id || "ind-aus-t20-2026"
                });

            } catch (error) {

                console.warn(
                    "Match discovery temporarily unavailable",
                    error
                );

            } finally {

                busy = false;
            }
        }

        discoverMatches();

        const timer = setInterval(discoverMatches, 10000);

        window.addEventListener("online", discoverMatches);

        return () => {

            active = false;

            clearInterval(timer);

            window.removeEventListener(
                "online",
                discoverMatches
            );
        };

    }, []);

    return discovery;
}