
import { useState, useEffect, useRef } from "react";
import { MessageCircle, Send, ShieldCheck } from "lucide-react";
import { sendChatMessage } from "../../services/api";

export default function LiveChatView({
    user,
    token,
    matchId,
    messages = [],
    connected,
    onNavigate,
    onMessageSent
}) {
    const [message, setMessage] = useState("");
    const [sending, setSending] = useState(false);
    const [error, setError] = useState("");
    const listRef = useRef(null);

    useEffect(() => {
        if (listRef.current) {
            listRef.current.scrollTop =
                listRef.current.scrollHeight;
        }
    }, [messages]);

    async function handleSend(event) {
        event.preventDefault();

        if (!user || !message.trim() || sending) {
            return;
        }

        setSending(true);
        setError("");

        try {
            const saved = await sendChatMessage({
                matchId,
                message: message.trim()
            }, token);

            setMessage("");
            onMessageSent?.(saved);

        } catch (exception) {
            setError(exception.message ||
                "Unable to send message.");
        } finally {
            setSending(false);
        }
    }

    return (
        <div className="live-chat-view">

            <div className="page-heading">
                <div>
                    <span className="eyebrow">FAN ZONE</span>
                    <h1><MessageCircle size={27} /> Live Chat</h1>
                    <p>Discuss the match with other cricket fans.</p>
                </div>
            </div>

            <section className="panel chat-panel">

                <div className="panel-heading">
                    <h3>Match Discussion</h3>
                    <span className="muted-text">
                        {connected ? "Connected" : "Disconnected"}
                    </span>
                </div>

                <div className="chat-moderation-notice">
                    <ShieldCheck size={17} />
                    Keep conversations respectful.
                    Messages are subject to moderation.
                </div>

                <div className="chat-message-list" ref={listRef}>

                    {messages.length === 0 && (
                        <p className="empty-state">
                            No messages yet. Start the conversation!
                        </p>
                    )}

                    {messages.map(item => (
                        <article
                            key={item.id}
                            className={`chat-message ${
                                String(item.userId) === String(user?.id)
                                    ? "own-message" : ""
                            }`}
                        >
                            <div className="chat-message-header">
                                <strong>{item.username}</strong>
                                <small>
                                    {new Date(item.timestamp)
                                        .toLocaleTimeString("en-IN", {
                                            hour: "2-digit",
                                            minute: "2-digit",
                                            timeZone: "Asia/Kolkata"
                                        })}
                                </small>
                            </div>

                            <p>{item.message}</p>
                        </article>
                    ))}

                </div>

                {error && (
                    <p className="error-message">{error}</p>
                )}

                {user ? (
                    <form
                        className="chat-input-form"
                        onSubmit={handleSend}
                    >
                        <textarea
                            value={message}
                            onChange={event =>
                                setMessage(event.target.value)
                            }
                            maxLength={500}
                            placeholder="Write your message..."
                            rows={2}
                        />

                        <small>{message.length}/500</small>

                        <button
                            className="primary-button"
                            disabled={sending || !message.trim()}
                            type="submit"
                        >
                            <Send size={17} />
                            {sending ? "Sending..." : "Send"}
                        </button>
                    </form>
                ) : (
                    <button
                        className="primary-button"
                        onClick={() => onNavigate("login")}
                    >
                        Login to Join the Discussion
                    </button>
                )}

            </section>

        </div>
    );
}

