import { useState, useRef, useEffect } from "react";
import {
    Bot,
    Send,
    Sparkles,
    UserRound,
    Volume2
} from "lucide-react";

import { askKrikbuzz } from "../../services/api";
import useVoiceAssistant from "../../hooks/useVoiceAssistant";
import VoiceControls from "./VoiceControls";
import "./VoiceAssistant.css";

const suggestedQuestions = [
    "What is the current score?",
    "What is the current run rate?",
    "Which team is batting?",
    "How many balls are left?",
    "Summarize the match so far."
];

export default function AskKrikbuzzView({
                                            user,
                                            token,
                                            matchId,
                                            onNavigate
                                        }) {
    const [question, setQuestion] = useState("");
    const [conversation, setConversation] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [autoSpeak, setAutoSpeak] = useState(false);

    const listRef = useRef(null);
    const activeRef = useRef(true);
    const requestRef = useRef(false);
    const autoSpeakRef = useRef(false);

    const voice = useVoiceAssistant();

    useEffect(() => {
        activeRef.current = true;

        return () => {
            activeRef.current = false;
        };
    }, []);

    useEffect(() => {
        if (listRef.current) {
            listRef.current.scrollTop =
                listRef.current.scrollHeight;
        }
    }, [conversation, loading]);

    function handleAutoSpeakChange(value) {
        autoSpeakRef.current = value;
        setAutoSpeak(value);
    }

    function handleTranscript(text) {
        if (!requestRef.current) {
            setQuestion(text.slice(0, 500));
        }
    }

    async function handleAsk(value) {
        const text = value.trim();

        if (!text || requestRef.current || !user) {
            return;
        }

        if (text.length > 500) {
            setError("Question cannot exceed 500 characters.");
            return;
        }

        requestRef.current = true;

        voice.stopListening();
        voice.stopSpeaking();
        voice.clearVoiceError();

        setLoading(true);
        setQuestion("");
        setError("");

        setConversation(previous => [
            ...previous,
            {
                role: "user",
                text
            }
        ].slice(-40));

        try {
            const response = await askKrikbuzz({
                matchId,
                question: text
            }, token);

            if (!activeRef.current) return;

            setConversation(previous => [
                ...previous,
                {
                    role: "assistant",
                    text: response.answer,
                    source: response.source
                }
            ].slice(-40));

            if (
                autoSpeakRef.current &&
                voice.synthesisSupported
            ) {
                voice.speak(response.answer);
            }

        } catch (exception) {
            if (activeRef.current) {
                setError(
                    exception.message ||
                    "Unable to generate an answer."
                );
            }
        } finally {
            requestRef.current = false;

            if (activeRef.current) {
                setLoading(false);
            }
        }
    }

    return (
        <div className="ask-krikbuzz-view">

            <div className="page-heading">
                <div>
                    <span className="eyebrow">
                        AI ASSISTANT
                    </span>

                    <h1>
                        <Bot size={28} />
                        Ask Krikbuzz
                    </h1>

                    <p>
                        Your intelligent voice-enabled
                        cricket assistant.
                    </p>
                </div>
            </div>

            <section className="panel ask-panel">

                <div className="panel-heading">
                    <h3>
                        <Sparkles size={20} />
                        Cricket Intelligence
                    </h3>

                    <span className="ai-label">
                        Voice Enabled
                    </span>
                </div>

                {!user ? (
                    <div className="empty-state">
                        <Bot size={48} />

                        <h3>
                            Ask questions about the match
                        </h3>

                        <p>
                            Login to access AI answers
                            and voice assistance.
                        </p>

                        <button
                            className="primary-button"
                            onClick={() => onNavigate("login")}
                        >
                            Login to Continue
                        </button>
                    </div>
                ) : (
                    <>
                        <div
                            className="ask-conversation"
                            ref={listRef}
                            role="log"
                            aria-live="polite"
                        >
                            {conversation.length === 0 && (
                                <div className="ask-welcome">
                                    <Bot size={42} />

                                    <h2>How can I help you?</h2>

                                    <p>
                                        Type or speak your questions
                                        about scores, run rates
                                        and match situations.
                                    </p>
                                </div>
                            )}

                            {conversation.map((item, index) => (
                                <article
                                    key={index}
                                    className={`ask-message ${item.role}`}
                                >
                                    {item.role === "user"
                                        ? <UserRound size={22} />
                                        : <Bot size={22} />
                                    }

                                    <div>
                                        <strong>
                                            {item.role === "user"
                                                ? "You"
                                                : "Krikbuzz"}
                                        </strong>

                                        <p>{item.text}</p>

                                        {item.role === "assistant" && (
                                            <div className="ask-answer-actions">

                                                {item.source && (
                                                    <small className="ai-label">
                                                        {item.source
                                                            .toUpperCase()
                                                            .includes("GEMINI")
                                                            ? "Gemini AI"
                                                            : "Match Data"}
                                                    </small>
                                                )}

                                                {voice.synthesisSupported && (
                                                    <button
                                                        type="button"
                                                        className="secondary-button read-aloud-button"
                                                        onClick={() =>
                                                            voice.speak(item.text)
                                                        }
                                                    >
                                                        <Volume2 size={15} />
                                                        Read Aloud
                                                    </button>
                                                )}
                                            </div>
                                        )}
                                    </div>
                                </article>
                            ))}

                            {loading && (
                                <div className="ai-thinking">
                                    <span />
                                    <span />
                                    <span />

                                    <p>
                                        Krikbuzz is analysing
                                        your question...
                                    </p>
                                </div>
                            )}
                        </div>

                        {error && (
                            <p
                                className="error-message"
                                role="alert"
                            >
                                {error}
                            </p>
                        )}

                        <div className="suggested-questions">
                            {suggestedQuestions.map(text => (
                                <button
                                    key={text}
                                    type="button"
                                    className="filter-button"
                                    disabled={loading || voice.listening}
                                    onClick={() => handleAsk(text)}
                                >
                                    {text}
                                </button>
                            ))}
                        </div>

                        <VoiceControls
                            voice={voice}
                            autoSpeak={autoSpeak}
                            onAutoSpeakChange={handleAutoSpeakChange}
                            onTranscript={handleTranscript}
                            disabled={loading}
                        />

                        <form
                            className="ask-input-form"
                            onSubmit={event => {
                                event.preventDefault();
                                handleAsk(question);
                            }}
                        >
                            <textarea
                                value={question}
                                onChange={event =>
                                    setQuestion(event.target.value)
                                }
                                placeholder="Type or speak your question..."
                                maxLength={500}
                                rows={2}
                                disabled={loading}
                            />

                            <button
                                className="primary-button"
                                disabled={
                                    loading ||
                                    voice.listening ||
                                    !question.trim()
                                }
                                type="submit"
                            >
                                <Send size={18} />
                                {loading ? "Thinking..." : "Ask"}
                            </button>
                        </form>

                        <div className="voice-input-footer">
                            <small>
                                {question.length}/500 characters
                            </small>

                            <small>
                                Voice language: English (India)
                            </small>
                        </div>

                        <div className="table-note">
                            Voice recognition requires microphone
                            permission and may use an online speech
                            recognition service. AI answers may contain
                            errors. Refer to the scorecard for simulated
                            match statistics.
                        </div>
                    </>
                )}
            </section>
        </div>
    );
}