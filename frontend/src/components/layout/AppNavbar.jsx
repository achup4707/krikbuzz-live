import {
    Trophy,
    Radio,
    LogIn,
    LogOut,
    UserPlus,
    UserCircle,
    Menu
} from "lucide-react";

import NotificationBell from "../notifications/NotificationBell";

export default function AppNavbar({
                                      user,
                                      connected = false,
                                      onNavigate,
                                      onLogout,
                                      onToggleSidebar,
                                      notifications = [],
                                      unreadCount = 0,
                                      onMarkAsRead,
                                      onMarkAllAsRead,
                                      onClearNotifications,
                                      onSelectMatch,
                                      onOpenNotificationSettings
                                  }) {

    return (
        <header className="app-navbar">

            <div className="navbar-left">

                <button
                    className="icon-button mobile-menu-button"
                    onClick={onToggleSidebar}
                    aria-label="Toggle navigation"
                >
                    <Menu size={22} />
                </button>

                <button
                    className="brand"
                    onClick={() => onNavigate("live")}
                >

                    <div className="brand-icon">
                        <Trophy size={24} />
                    </div>

                    <div className="brand-text">

                        <strong>
                            Krikbuzz
                            <span> Live</span>
                        </strong>

                        <small>
                            THE CRICKET EXPERIENCE
                        </small>

                    </div>

                </button>

            </div>

            <div className="navbar-right">

                <div className={
                         `connection-status ${
                             connected ? "online" : "offline"
                         }`
                     }>

                    <Radio size={15} />

                    <span>
                        {connected
                            ? "Connected"
                            : "Disconnected"}
                    </span>

                </div>

                {/* Live notification bell */}

                <NotificationBell
                    notifications={notifications}
                    unreadCount={unreadCount}
                    onMarkAsRead={onMarkAsRead}
                    onMarkAllAsRead={onMarkAllAsRead}
                    onClear={onClearNotifications}
                    onSelectMatch={onSelectMatch}
                    onOpenSettings={onOpenNotificationSettings}
                />

                {user ? (

                    <>

                        <button
                            className="navbar-user"
                            onClick={() => onNavigate("badges")}
                        >

                            <UserCircle size={22} />

                            <span>{user.username}</span>

                        </button>

                        <button
                            className="secondary-button"
                            onClick={onLogout}
                        >

                            <LogOut size={17} />

                            <span>Logout</span>

                        </button>

                    </>

                ) : (

                    <>

                        <button
                            className="secondary-button"
                            onClick={() => onNavigate("login")}
                        >

                            <LogIn size={17} />

                            <span>Login</span>

                        </button>

                        <button
                            className="primary-button"
                            onClick={() => onNavigate("register")}
                        >

                            <UserPlus size={17} />

                            <span>Register</span>

                        </button>

                    </>

                )}

            </div>

        </header>
    );
}