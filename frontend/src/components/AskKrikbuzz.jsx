import { useState } from "react";
import { useAuth } from "../context/AuthContext";
import { askKrikbuzz } from "../services/api";

const SUGGESTED_QUESTIONS = [
    "What is the current score?",
    "What is the current run rate?",
    "How many wickets have fallen?",
    "Summarize the last 6 balls.",
    "What is a yorker?",
    "What is a powerplay?"
];

export default function AskKrikbuzz({
                                        matchId,
                                        onNavigate
                                    }) {

    const {
        token,
        isAuthenticated,
        logout
    } = useAuth();

    const [question, setQuestion] = useState("");

    const [conversations, setConversations] =
        useState([]);

    const [asking, setAsking] = useState(false);

    const [error, setError] = useState("");

    // Send question to the backend

    async function handleAsk(inputQuestion) {

        const trimmedQuestion =
            inputQuestion.trim();

        if (
            !isAuthenticated ||
            !matchId ||
            !trimmedQuestion ||
            asking
        ) {
            return;
        }

        if (trimmedQuestion.length > 500) {

            setError(
                "Question cannot exceed 500 characters."
            );

            return;
        }

        setAsking(true);
        setError("");

        try {

            const response = await askKrikbuzz(
                matchId,
                trimmedQuestion,
                token
            );

            const conversation = {

                id: crypto.randomUUID(),

                question: trimmedQuestion,

                answer: response.answer,

                source: response.source,

                timestamp: new Date().toISOString()
            };

            setConversations((previous) =>
                [conversation, ...previous].slice(0, 20)
            );

            setQuestion("");

        } catch (err) {

            if (err.status === 401) {

                logout();

                onNavigate("login");

                return;
            }

            setError(
                err.message ||
                "Unable to get an answer."
            );

        } finally {

            setAsking(false);
        }
    }

    // Handle form submission

    function handleSubmit(event) {

        event.preventDefault();

        handleAsk(question);
    }

    return (

        <section className="panel ask-ai-card">

            {/* Panel header */}

            <div className="panel-header">

                <div>

                    <h2>Ask Krikbuzz AI</h2>

                    <p className="panel-subtitle">
                        Your intelligent cricket assistant
                    </p>

                </div>

                <span className="panel-icon">
                    ✨
                </span>

            </div>

            <div className="ai-powered-label">

                ✨ Powered by Google Gemini

            </div>

            {/* Guest user */}

            {!isAuthenticated ? (

                <div className="empty-state">

                    <span className="empty-icon">
                        🤖
                    </span>

                    <h3>Curious about the match?</h3>

                    <p>
                        Log in to ask questions about
                        live scores, match statistics
                        and cricket.
                    </p>

                    <button
                        type="button"
                        className="primary-button"
                        onClick={() => onNavigate("login")}
                    >

                        Log in to Ask AI

                    </button>

                </div>

            ) : (

                <>

                    {/* Suggested questions */}

                    <div className="suggested-questions">

                        <h3>Suggested Questions</h3>

                        <div className="question-list">

                            {SUGGESTED_QUESTIONS.map(
                                (suggestion) => (

                                    <button
                                        key={suggestion}
                                        type="button"
                                        className="suggested-question"
                                        disabled={
                                            asking || !matchId
                                        }
                                        onClick={() =>
                                            handleAsk(suggestion)
                                        }
                                    >

                                        {suggestion}

                                    </button>

                                )
                            )}

                        </div>

                    </div>

                    {/* Question input */}

                    <form
                        className="ask-form"
                        onSubmit={handleSubmit}
                    >

                        <label htmlFor="ai-question">

                            Ask anything about cricket

                        </label>

                        <textarea
                            id="ai-question"
                            placeholder="Ask about the match, score, run rate..."
                            value={question}
                            onChange={(event) =>
                                setQuestion(event.target.value)
                            }
                            maxLength={500}
                            rows={3}
                            disabled={asking || !matchId}
                            required
                        />

                        <div className="ask-form-footer">

                            <span>
                                {question.length}/500
                            </span>

                            <button
                                type="submit"
                                className="ask-button"
                                disabled={
                                    asking ||
                                    !matchId ||
                                    !question.trim()
                                }
                            >

                                {asking
                                    ? "Thinking..."
                                    : "✨ Ask AI"}

                            </button>

                        </div>

                    </form>

                    {/* Loading state */}

                    {asking && (

                        <div
                            className="ai-loading"
                            role="status"
                        >

                            <span className="loading-spinner" />

                            <p>
                                Krikbuzz AI is preparing
                                your answer...
                            </p>

                        </div>

                    )}

                    {/* Error message */}

                    {error && (

                        <div
                            className="error-message"
                            role="alert"
                        >

                            {error}

                        </div>

                    )}

                    {/* Conversation history */}

                    <div className="ai-conversations">

                        <div className="conversation-header">

                            <h3>Recent Answers</h3>

                            {conversations.length > 0 && (

                                <button
                                    type="button"
                                    className="text-button"
                                    disabled={asking}
                                    onClick={() =>
                                        setConversations([])
                                    }
                                >

                                    Clear history

                                </button>

                            )}

                        </div>

                        {conversations.length === 0 ? (

                            <div className="empty-state">

                                <span className="empty-icon">
                                    🤖
                                </span>

                                <p>
                                    Your AI answers will
                                    appear here.
                                </p>

                            </div>

                        ) : (

                            conversations.map(
                                (conversation) => (

                                    <article
                                        key={conversation.id}
                                        className="ai-conversation"
                                    >

                                        <div className="ai-question">

                                            <span className="question-label">
                                                You asked
                                            </span>

                                            <p>
                                                {conversation.question}
                                            </p>

                                        </div>

                                        <div className="ai-answer">

                                            <div className="ai-answer-header">

                                                <strong>
                                                    ✨ Krikbuzz AI
                                                </strong>

                                                <span
                                                    className={
                                                        `ai-source ${
                                                            conversation.source === "AI"
                                                                ? "ai-generated"
                                                                : "fallback"
                                                        }`
                                                    }
                                                >

                                                    {conversation.source === "AI"
                                                        ? "Gemini AI"
                                                        : "Match Data"}

                                                </span>

                                            </div>

                                            <p className="ai-answer-text">

                                                {conversation.answer}

                                            </p>

                                        </div>

                                    </article>

                                )
                            )
                        )}

                    </div>

                    <p className="ai-disclaimer">

                        AI-generated answers may contain
                        inaccuracies. Match information
                        is based on our simulated match.
                        Questions may be sent to Google Gemini.
                        Avoid sharing personal information.

                    </p>

                </>
            )}

        </section>
    );
}