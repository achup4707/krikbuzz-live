import { useState } from "react";
import { useAuth } from "../context/AuthContext";

export default function Register({ onNavigate }) {

    const { register } = useAuth();

    const [username, setUsername] = useState("");

    const [email, setEmail] = useState("");

    const [password, setPassword] = useState("");

    const [confirmPassword, setConfirmPassword] =
        useState("");

    const [showPassword, setShowPassword] =
        useState(false);

    const [error, setError] = useState("");

    const [success, setSuccess] = useState("");

    const [submitting, setSubmitting] =
        useState(false);

    async function handleSubmit(event) {

        event.preventDefault();

        setError("");
        setSuccess("");

        // Validate username
        if (username.trim().length < 3) {

            setError(
                "Username must contain at least 3 characters."
            );

            return;
        }

        // Validate password length
        if (password.length < 8) {

            setError(
                "Password must contain at least 8 characters."
            );

            return;
        }

        // BCrypt password byte limit
        if (new TextEncoder().encode(password).length > 72) {

            setError("Password cannot exceed 72 bytes.");

            return;
        }

        // Confirm both passwords match
        if (password !== confirmPassword) {

            setError("Passwords do not match.");

            return;
        }

        setSubmitting(true);

        try {

            await register(
                username.trim(),
                email.trim(),
                password
            );

            setSuccess(
                "Account created successfully! You can now log in."
            );

            setUsername("");
            setEmail("");
            setPassword("");
            setConfirmPassword("");

        } catch (err) {

            setError(
                err.message || "Registration failed."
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

                <h2>Create your account</h2>

                <p className="auth-subtitle">
                    Join the cricket community and start
                    making predictions.
                </p>

                {error && (

                    <div
                        className="error-message"
                        role="alert"
                    >
                        {error}
                    </div>
                )}

                {success && (

                    <div
                        className="success-message"
                        role="status"
                    >
                        {success}
                    </div>
                )}

                <form
                    className="auth-form"
                    onSubmit={handleSubmit}
                >

                    <div className="form-group">

                        <label htmlFor="register-username">
                            Username
                        </label>

                        <input
                            id="register-username"
                            type="text"
                            placeholder="Choose a username"
                            value={username}
                            onChange={(event) =>
                                setUsername(event.target.value)
                            }
                            autoComplete="username"
                            minLength={3}
                            maxLength={50}
                            required
                            disabled={submitting}
                        />

                    </div>

                    <div className="form-group">

                        <label htmlFor="register-email">
                            Email address
                        </label>

                        <input
                            id="register-email"
                            type="email"
                            placeholder="Enter your email"
                            value={email}
                            onChange={(event) =>
                                setEmail(event.target.value)
                            }
                            autoComplete="email"
                            maxLength={255}
                            required
                            disabled={submitting}
                        />

                    </div>

                    <div className="form-group">

                        <label htmlFor="register-password">
                            Password
                        </label>

                        <div className="password-field">

                            <input
                                id="register-password"
                                type={
                                    showPassword
                                        ? "text"
                                        : "password"
                                }
                                placeholder="Minimum 8 characters"
                                value={password}
                                onChange={(event) =>
                                    setPassword(event.target.value)
                                }
                                autoComplete="new-password"
                                minLength={8}
                                maxLength={72}
                                required
                                disabled={submitting}
                            />

                            <button
                                type="button"
                                className="password-toggle"
                                aria-pressed={showPassword}
                                onClick={() =>
                                    setShowPassword(!showPassword)
                                }
                            >
                                {showPassword ? "Hide" : "Show"}
                            </button>

                        </div>

                    </div>

                    <div className="form-group">

                        <label htmlFor="confirm-password">
                            Confirm password
                        </label>

                        <input
                            id="confirm-password"
                            type={
                                showPassword
                                    ? "text"
                                    : "password"
                            }
                            placeholder="Re-enter your password"
                            value={confirmPassword}
                            onChange={(event) =>
                                setConfirmPassword(
                                    event.target.value
                                )
                            }
                            autoComplete="new-password"
                            required
                            disabled={submitting}
                        />

                    </div>

                    <button
                        type="submit"
                        className="primary-button"
                        disabled={submitting}
                    >
                        {submitting
                            ? "Creating account..."
                            : "Create account"}
                    </button>

                </form>

                <p className="auth-switch">

                    Already have an account?{" "}

                    <button
                        type="button"
                        className="text-button"
                        onClick={() => onNavigate("login")}
                    >
                        Log in
                    </button>

                </p>

                <button
                    type="button"
                    className="guest-button"
                    onClick={() => onNavigate("dashboard")}
                >
                    Continue as guest
                </button>

            </div>

        </main>
    );
}
