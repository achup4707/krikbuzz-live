import { WifiOff, Clock } from "lucide-react";
import useOnlineStatus from "../../hooks/useOnlineStatus";
import "./OfflineBanner.css";

export default function OfflineBanner({
                                          savedAt,
                                          cached = false
                                      }) {
    const online = useOnlineStatus();

    if (online && !cached) {
        return null;
    }

    return (
        <div className="offline-banner" role="status">
            <WifiOff size={22} />

            <div className="offline-banner-content">
                <strong>
                    {online
                        ? "Showing Saved Scorecard"
                        : "You Are Offline"}
                </strong>

                <p>
                    Live updates are unavailable.
                    Saved scores may not reflect the latest match status.
                </p>

                {savedAt && (
                    <div className="offline-timestamp">
                        <Clock size={14} />

                        Last saved: {
                        new Date(savedAt).toLocaleString(
                            "en-IN",
                            {
                                timeZone: "Asia/Kolkata"
                            }
                        )
                    } IST
                    </div>
                )}
            </div>
        </div>
    );
}