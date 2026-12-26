import { useAuth } from "../context/AuthContext";

export default function Navbar({
                                   onNavigate,
                                   connected = false
                               }) {

    const {
        user,
        isAuthenticated,
        logout
    } = useAuth();

    function handleLogout() {

        logout();

        onNavigate("dashboard");
    }

    return (

        <header className="navbar">

            <div className="navbar-container">

                {/* Application logo */}

                <button
                    type="button"
                    className="navbar-brand"
                    onClick={() => onNavigate("dashboard")}
                >

                    <span className="navbar-logo">
                        🏏
                    </span>

                    <span className="brand-name">
                        Krikbuzz
                        <span className="brand-highlight">
                            {" "}Live
                        </span>
                    </span>

                </button>

                {/* Connection status */}

                <div
                    className={
                        `connection-status ${
                            connected
                                ? "connected"
                                : "disconnected"
                        }`
                    }
                    role="status"
                >

                    <span className="connection-dot" />

                    <span>
                        {connected
                            ? "Live connected"
                            : "Disconnected"}
                    </span>

                </div>

                {/* Authentication controls */}

                <div className="navbar-actions">

                    {isAuthenticated ? (

                        <>

                            <div className="user-profile">

                                <span className="user-avatar">

                                    {user?.username
                                        ?.charAt(0)
                                        .toUpperCase() || "U"}

                                </span>

                                <span className="user-name">

                                    {user?.username}

                                </span>

                            </div>

                            <button
                                type="button"
                                className="logout-button"
                                onClick={handleLogout}
                            >
                                Log out
                            </button>

                        </>

                    ) : (

                        <>

                            <button
                                type="button"
                                className="nav-login-button"
                                onClick={() =>
                                    onNavigate("login")
                                }
                            >
                                Log in
                            </button>

                            <button
                                type="button"
                                className="nav-register-button"
                                onClick={() =>
                                    onNavigate("register")
                                }
                            >
                                Register
                            </button>

                        </>
                    )}

                </div>

            </div>

        </header>
    );
}
