import { useState } from "react";

import AppNavbar from "./AppNavbar";
import Sidebar from "./Sidebar";
import MatchSelector from "./MatchSelector";
import NotificationToast from "../notifications/NotificationToast";

export default function DashboardLayout({
                                            user,
                                            connected = false,
                                            activePage = "live",
                                            fixtures = [],
                                            selectedMatchId,
                                            onSelectMatch,
                                            onNavigate,
                                            onLogout,
                                            notifications = [],
                                            unreadCount = 0,
                                            activeToast = null,
                                            onMarkAsRead,
                                            onMarkAllAsRead,
                                            onClearNotifications,
                                            onDismissToast,
                                            onOpenNotificationSettings,
                                            children
                                        }) {

    const [sidebarOpen, setSidebarOpen] =
        useState(false);

    return (

        <div className="app-shell">

            <AppNavbar
                user={user}
                connected={connected}
                onNavigate={onNavigate}
                onLogout={onLogout}

                onToggleSidebar={() =>
                    setSidebarOpen(previous => !previous)
                }

                notifications={notifications}
                unreadCount={unreadCount}
                onMarkAsRead={onMarkAsRead}
                onMarkAllAsRead={onMarkAllAsRead}
                onClearNotifications={onClearNotifications}
                onSelectMatch={onSelectMatch}
                onOpenNotificationSettings={
                    onOpenNotificationSettings
                }
            />

            <div className="app-body">

                <Sidebar
                    activePage={activePage}
                    onNavigate={onNavigate}
                    open={sidebarOpen}
                    onClose={() => setSidebarOpen(false)}
                />

                <main className="app-main">

                    <MatchSelector
                        fixtures={fixtures}
                        selectedMatchId={selectedMatchId}
                        onSelectMatch={onSelectMatch}
                    />

                    <div className="dashboard-content">

                        {children}

                    </div>

                    <footer className="dashboard-footer">

                        <span>
                            © 2026 Krikbuzz Live
                        </span>

                        <span>
                            Simulated matches · AI-powered insights
                        </span>

                    </footer>

                </main>

            </div>

            {/* Animated live match notification */}

            <NotificationToast
                notification={activeToast}
                onDismiss={onDismissToast}
                onSelectMatch={onSelectMatch}
            />

        </div>
    );
}