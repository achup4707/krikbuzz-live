import { useState, useEffect, useRef } from "react";
import { useAuth } from "../context/AuthContext";
import { sendChatMessage } from "../services/api";

export default function LiveChat({
                                     matchId,
                                     messages = [],
                                     connected = false,
                                     onNavigate,
                                     onMessageSent
                                 }) {

    const {
        user,
        token,
        isAuthenticated,
        logout
    } = useAuth();

    const [message, setMessage] = useState("");

    const [error, setError] = useState("");

    const [sending, setSending] = useState(false);

    const chatListRef = useRef(null);

    // Sort messages from oldest to newest

    const sortedMessages = [...messages].sort(
        (a, b) =>
            new Date(a.timestamp) -
            new Date(b.timestamp) ||
            a.id - b.id
    );

    // Automatically scroll to the latest message

    useEffect(() => {

        if (chatListRef.current) {

            chatListRef.current.scrollTop =
                chatListRef.current.scrollHeight;
        }

    }, [messages]);

    // Format message timestamp

    function formatTime(timestamp) {

        if (!timestamp) {
            return "";
        }

        const date = new Date(timestamp);

        if (Number.isNaN(date.getTime())) {
            return "";
        }

        return date.toLocaleTimeString([], {
            hour: "2-digit",
            minute: "2-digit"
        });
    }

    // Send chat message

    async function handleSubmit(event) {

        event.preventDefault();

        const trimmedMessage = message.trim();

        if (
            !isAuthenticated ||
            !connected ||
            !matchId ||
            !trimmedMessage ||
            sending
        ) {
            return;
        }

        if (trimmedMessage.length > 500) {

            setError(
                "Message cannot exceed 500 characters."
            );

            return;
        }

        setError("");
        setSending(true);

        try {

            const savedMessage = await sendChatMessage(
                matchId,
                trimmedMessage,
                token
            );

            setMessage("");

            onMessageSent?.(savedMessage);

        } catch (err) {

            if (err.status === 401) {

                logout();
                onNavigate("login");

                return;
            }

            setError(
                err.message ||
                "Unable to send message."
            );

        } finally {

            setSending(false);
        }
    }

    return (

        <section className="panel live-chat-card">

            {/* Chat header */}

            <div className="panel-header">

                <div>

                    <h2>Live Fan Chat</h2>

                    <p className="panel-subtitle">
                        Connect with fellow cricket fans
                    </p>

                </div>

                <span className="panel-icon">
                    💬
                </span>

            </div>

            {/* Connection status */}

            <div className="chat-status">

                <span
                    className={
                        `chat-connection ${
                            connected
                                ? "connected"
                                : "disconnected"
                        }`
                    }
                >

                    <span className="connection-dot" />

                    {connected
                        ? "Chat connected"
                        : "Chat disconnected"}

                </span>

                <span className="moderation-label">
                    🛡️ AI Moderated
                </span>

            </div>

            {/* Chat messages */}

            <div
                className="chat-message-list"
                ref={chatListRef}
                role="log"
                aria-label="Live chat messages"
            >

                {sortedMessages.length === 0 ? (

                    <div className="empty-state">

                        <span className="empty-icon">
                            💬
                        </span>

                        <h3>No messages yet</h3>

                        <p>
                            Start the conversation!
                        </p>

                    </div>

                ) : (

                    sortedMessages.map((chat) => {

                        const isOwnMessage =
                            user?.id === chat.userId;

                        return (

                            <article
                                key={chat.id}
                                className={
                                    `chat-message ${
                                        isOwnMessage
                                            ? "own-message"
                                            : ""
                                    }`
                                }
                            >

                                <span className="chat-avatar">

                                    {chat.username
                                        ?.charAt(0)
                                        .toUpperCase() || "U"}

                                </span>

                                <div className="chat-content">

                                    <div className="chat-message-header">

                                        <strong>

                                            {chat.username}

                                            {isOwnMessage && (

                                                <span className="you-label">
                                                    {" "}(You)
                                                </span>

                                            )}

                                        </strong>

                                        <span className="chat-time">

                                            {formatTime(
                                                chat.timestamp
                                            )}

                                        </span>

                                    </div>

                                    <p className="chat-text">

                                        {chat.message}

                                    </p>

                                </div>

                            </article>
                        );
                    })
                )}

            </div>

            {/* Error messages */}

            {error && (

                <div
                    className="error-message"
                    role="alert"
                >

                    {error}

                </div>

            )}

            {/* Message input */}

            {isAuthenticated ? (

                <form
                    className="chat-form"
                    onSubmit={handleSubmit}
                >

                    <div className="chat-input-wrapper">

                        <input
                            type="text"
                            aria-label="Chat message"
                            placeholder={
                                connected
                                    ? "Type your message..."
                                    : "Waiting for connection..."
                            }
                            value={message}
                            onChange={(event) =>
                                setMessage(event.target.value)
                            }
                            maxLength={500}
                            disabled={
                                sending ||
                                !connected ||
                                !matchId
                            }
                            required
                        />

                        <button
                            type="submit"
                            className="chat-send-button"
                            disabled={
                                sending ||
                                !connected ||
                                !matchId ||
                                !message.trim()
                            }
                        >

                            {sending
                                ? "Sending..."
                                : "Send"}

                        </button>

                    </div>

                    <div className="chat-form-footer">

                        <span>
                            Keep the conversation respectful.
                        </span>

                        <span>
                            {message.length}/500
                        </span>

                    </div>

                </form>

            ) : (

                <div className="chat-login-notice">

                    <p>
                        Log in to join the conversation.
                    </p>

                    <button
                        type="button"
                        className="primary-button"
                        onClick={() => onNavigate("login")}
                    >

                        Log in to chat

                    </button>

                </div>

            )}

        </section>
    );
}
