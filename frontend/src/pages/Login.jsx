import { useState } from "react";
import { useAuth } from "../context/AuthContext";

export default function Login({
                                  onNavigate,
                                  onSuccess
                              }) {

    const { login } = useAuth();

    const [email, setEmail] = useState("");

    const [password, setPassword] = useState("");

    const [showPassword, setShowPassword] =
        useState(false);

    const [error, setError] = useState("");

    const [submitting, setSubmitting] =
        useState(false);

    async function handleSubmit(event) {

        event.preventDefault();

        setError("");

        setSubmitting(true);

        try {

            await login(email.trim(), password);

            onSuccess?.();

        } catch (err) {

            setError(
                err.message || "Unable to log in."
            );

        } finally {

            setSubmitting(false);
        }
    }

    return (

        <main className="auth-page">

            <div className="auth-card">

                <div className="auth-brand">

                    <span className="auth-logo">
                        🏏
                    </span>

                    <h1>Krikbuzz Live</h1>

                    <p>
                        Your ultimate live cricket experience
                    </p>

                </div>

                <h2>Welcome back</h2>

                <p className="auth-subtitle">
                    Log in to predict, chat and explore
                    live cricket.
                </p>

                {error && (

                    <div
                        className="error-message"
                        role="alert"
                    >
                        {error}
                    </div>
                )}

                <form
                    className="auth-form"
                    onSubmit={handleSubmit}
                >

                    <div className="form-group">

                        <label htmlFor="login-email">
                            Email address
                        </label>

                        <input
                            id="login-email"
                            type="email"
                            placeholder="Enter your email"
                            value={email}
                            onChange={(event) =>
                                setEmail(event.target.value)
                            }
                            autoComplete="email"
                            required
                            disabled={submitting}
                        />

                    </div>

                    <div className="form-group">

                        <label htmlFor="login-password">
                            Password
                        </label>

                        <div className="password-field">

                            <input
                                id="login-password"
                                type={
                                    showPassword
                                        ? "text"
                                        : "password"
                                }
                                placeholder="Enter your password"
                                value={password}
                                onChange={(event) =>
                                    setPassword(
                                        event.target.value
                                    )
                                }
                                autoComplete="current-password"
                                required
                                disabled={submitting}
                            />

                            <button
                                type="button"
                                className="password-toggle"
                                aria-pressed={showPassword}
                                onClick={() =>
                                    setShowPassword(
                                        !showPassword
                                    )
                                }
                            >
                                {showPassword ? "Hide" : "Show"}
                            </button>

                        </div>

                    </div>

                    <button
                        type="submit"
                        className="primary-button"
                        disabled={submitting}
                    >

                        {submitting
                            ? "Logging in..."
                            : "Log in"}

                    </button>

                </form>

                <p className="auth-switch">

                    Don't have an account?{" "}

                    <button
                        type="button"
                        className="text-button"
                        onClick={() =>
                            onNavigate("register")
                        }
                    >
                        Register
                    </button>

                </p>

                <button
                    type="button"
                    className="guest-button"
                    onClick={() =>
                        onNavigate("dashboard")
                    }
                >
                    Continue as guest
                </button>

            </div>

        </main>
    );
}