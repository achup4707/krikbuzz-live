import { useState, useEffect, useRef } from "react";
import {
    Bell,
    X,
    CheckCheck,
    Trash2,
    Trophy,
    Zap,
    Target,
    Settings
} from "lucide-react";

import "./Notifications.css";

function EventIcon({ type }) {
    if (type === "WICKET") {
        return <Target size={20} />;
    }

    if (type === "SIX") {
        return <Zap size={20} />;
    }

    return <Trophy size={20} />;
}

export default function NotificationBell({
                                             notifications = [],
                                             unreadCount = 0,
                                             onMarkAsRead,
                                             onMarkAllAsRead,
                                             onClear,
                                             onSelectMatch,
                                             onOpenSettings
                                         }) {
    const [open, setOpen] = useState(false);
    const containerRef = useRef(null);

    useEffect(() => {
        function handleOutsideClick(event) {
            if (!containerRef.current?.contains(event.target)) {
                setOpen(false);
            }
        }

        function handleEscape(event) {
            if (event.key === "Escape") {
                setOpen(false);
            }
        }

        document.addEventListener(
            "mousedown",
            handleOutsideClick
        );

        document.addEventListener(
            "keydown",
            handleEscape
        );

        return () => {
            document.removeEventListener(
                "mousedown",
                handleOutsideClick
            );

            document.removeEventListener(
                "keydown",
                handleEscape
            );
        };
    }, []);

    function selectNotification(notification) {
        onMarkAsRead?.(notification.eventId);
        onSelectMatch?.(notification.matchId);
        setOpen(false);
    }

    return (
        <div
            className="notification-bell-container"
            ref={containerRef}
        >
            <button
                type="button"
                className="notification-bell-button"
                aria-label={`Notifications, ${unreadCount} unread`}
                aria-expanded={open}
                onClick={() => setOpen(previous => !previous)}
            >
                <Bell size={22} />

                {unreadCount > 0 && (
                    <span className="notification-count">
                        {unreadCount > 99 ? "99+" : unreadCount}
                    </span>
                )}
            </button>

            {open && (
                <section className="notification-dropdown">

                    <div className="notification-header">
                        <div>
                            <h3>Notifications</h3>
                            <span>{unreadCount} unread</span>
                        </div>

                        <button
                            type="button"
                            className="notification-icon-button"
                            aria-label="Close notifications"
                            onClick={() => setOpen(false)}
                        >
                            <X size={18} />
                        </button>
                    </div>

                    <div className="notification-actions">
                        <button
                            type="button"
                            onClick={onMarkAllAsRead}
                        >
                            <CheckCheck size={15} />
                            Mark all read
                        </button>

                        <button
                            type="button"
                            onClick={onClear}
                        >
                            <Trash2 size={15} />
                            Clear
                        </button>
                    </div>

                    <div className="notification-list">

                        {notifications.length === 0 ? (
                            <div className="notification-empty">
                                <Bell size={30} />
                                <strong>No notifications yet</strong>
                                <p>
                                    Wickets, sixes and match results
                                    will appear here.
                                </p>
                            </div>
                        ) : (
                            notifications.map(notification => (
                                <button
                                    type="button"
                                    key={notification.eventId}
                                    className={
                                        `notification-item ${
                                            notification.read
                                                ? ""
                                                : "notification-unread"
                                        }`
                                    }
                                    onClick={() =>
                                        selectNotification(notification)
                                    }
                                >
                                    <span className={
                                              `notification-event-icon ${
                                                  notification.eventType.toLowerCase()
                                              }`
                                          }>
                                        <EventIcon
                                            type={notification.eventType}
                                        />
                                    </span>

                                    <div className="notification-item-content">
                                        <strong>
                                            {notification.title}
                                        </strong>

                                        <p>{notification.message}</p>

                                        <small>
                                            {new Date(
                                                notification.timestamp ||
                                                notification.receivedAt
                                            ).toLocaleTimeString(
                                                "en-IN",
                                                {
                                                    hour: "2-digit",
                                                    minute: "2-digit",
                                                    timeZone: "Asia/Kolkata"
                                                }
                                            )} IST
                                        </small>
                                    </div>

                                    {!notification.read && (
                                        <span className="notification-unread-dot" />
                                    )}
                                </button>
                            ))
                        )}
                    </div>

                    <button
                        type="button"
                        className="notification-settings-button"
                        onClick={() => {
                            setOpen(false);
                            onOpenSettings?.();
                        }}
                    >
                        <Settings size={17} />
                        Notification preferences
                    </button>

                </section>
            )}
        </div>
    );
}