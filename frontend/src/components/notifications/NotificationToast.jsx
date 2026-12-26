import { useEffect } from "react";
import {
    X,
    Trophy,
    Zap,
    Target,
    ArrowRight
} from "lucide-react";

import "./Notifications.css";

const TOAST_DURATION = 5000;

export default function NotificationToast({
                                              notification,
                                              onDismiss,
                                              onSelectMatch
                                          }) {
    useEffect(() => {
        if (!notification) return;

        const timer = setTimeout(() => {
            onDismiss?.();
        }, TOAST_DURATION);

        return () => clearTimeout(timer);

    }, [notification, onDismiss]);

    if (!notification) {
        return null;
    }

    const isWicket =
        notification.eventType === "WICKET";

    const isSix =
        notification.eventType === "SIX";

    const Icon = isWicket
        ? Target
        : isSix
            ? Zap
            : Trophy;

    const label = isWicket
        ? "WICKET!"
        : isSix
            ? "SIX!"
            : "MATCH RESULT";

    return (
        <div
            key={notification.eventId}
            className={
                `match-notification-toast ${
                    notification.eventType.toLowerCase()
                }`
            }
            role="status"
            aria-live="polite"
        >
            <div className="toast-event-icon">
                <Icon size={30} />
            </div>

            <div className="toast-content">

                <span className="toast-event-label">
                    {label}
                </span>

                <h3>{notification.title}</h3>

                <p>{notification.message}</p>

                <button
                    type="button"
                    className="toast-view-match"
                    onClick={() => {
                        onSelectMatch?.(
                            notification.matchId
                        );

                        onDismiss?.();
                    }}
                >
                    View match
                    <ArrowRight size={14} />
                </button>
            </div>

            <button
                type="button"
                className="toast-close"
                aria-label="Dismiss notification"
                onClick={onDismiss}
            >
                <X size={18} />
            </button>

            <div className="toast-progress" />
        </div>
    );
}