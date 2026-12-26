import { useState, useRef, useEffect, useCallback } from "react";

export default function useVoiceAssistant() {
    const SpeechRecognition =
        window.SpeechRecognition || window.webkitSpeechRecognition;

    const recognitionSupported = Boolean(SpeechRecognition);

    const synthesisSupported =
        "speechSynthesis" in window &&
        "SpeechSynthesisUtterance" in window;

    const [listening, setListening] = useState(false);
    const [speaking, setSpeaking] = useState(false);
    const [transcript, setTranscript] = useState("");
    const [voiceError, setVoiceError] = useState("");

    const recognitionRef = useRef(null);
    const utteranceRef = useRef(null);
    const activeRef = useRef(true);

    const stopSpeaking = useCallback(() => {
        utteranceRef.current = null;

        if ("speechSynthesis" in window) {
            window.speechSynthesis.cancel();
        }

        setSpeaking(false);
    }, []);

    const stopListening = useCallback(() => {
        const recognition = recognitionRef.current;

        if (recognition) {
            try {
                recognition.stop();
            } catch {
                recognitionRef.current = null;
                setListening(false);
            }
        }
    }, []);

    function startListening(onResult, language = "en-IN") {
        setVoiceError("");

        if (!recognitionSupported) {
            setVoiceError(
                "Voice recognition is not supported by this browser. Please type your question."
            );
            return;
        }

        if (recognitionRef.current) {
            return;
        }

        stopSpeaking();
        setTranscript("");

        const recognition = new SpeechRecognition();

        recognition.lang = language;
        recognition.continuous = false;
        recognition.interimResults = true;
        recognition.maxAlternatives = 1;

        recognitionRef.current = recognition;

        recognition.onstart = () => {
            if (activeRef.current) {
                setListening(true);
            }
        };

        recognition.onresult = event => {
            if (!activeRef.current) return;

            let text = "";
            let finalText = "";

            for (let i = 0; i < event.results.length; i++) {
                const result = event.results[i];

                text += result[0].transcript + " ";

                if (result.isFinal) {
                    finalText += result[0].transcript + " ";
                }
            }

            setTranscript(text.trim());

            if (finalText.trim()) {
                onResult?.(finalText.trim());
            }
        };

        recognition.onerror = event => {
            if (!activeRef.current) return;

            const errors = {
                "not-allowed":
                    "Microphone permission was denied.",
                "service-not-allowed":
                    "Speech recognition service is unavailable.",
                "no-speech":
                    "No speech detected. Please try again.",
                "audio-capture":
                    "No microphone was detected.",
                "network":
                    "Voice recognition encountered a network error."
            };

            if (event.error !== "aborted") {
                setVoiceError(
                    errors[event.error] ||
                    "Voice recognition failed. Please try again."
                );
            }

            setListening(false);
        };

        recognition.onend = () => {
            if (recognitionRef.current === recognition) {
                recognitionRef.current = null;
            }

            if (activeRef.current) {
                setListening(false);
            }
        };

        try {
            recognition.start();
        } catch {
            recognitionRef.current = null;
            setListening(false);
            setVoiceError("Unable to start the microphone.");
        }
    }

    function speak(text, language = "en-IN") {
        setVoiceError("");

        if (!synthesisSupported) {
            setVoiceError(
                "Speech playback is not supported by this browser."
            );
            return;
        }

        if (!text?.trim()) return;

        stopListening();
        stopSpeaking();

        const cleanText = text
            .replace(/[*#`_]/g, "")
            .replace(/\s+/g, " ")
            .trim();

        if (!cleanText) return;

        const utterance =
            new SpeechSynthesisUtterance(cleanText);

        utterance.lang = language;
        utterance.rate = 0.95;
        utterance.pitch = 1;
        utterance.volume = 1;

        const voices = window.speechSynthesis.getVoices();

        const preferredVoice =
            voices.find(voice => voice.lang === language) ||
            voices.find(voice => voice.lang.startsWith("en"));

        if (preferredVoice) {
            utterance.voice = preferredVoice;
        }

        utteranceRef.current = utterance;

        utterance.onstart = () => {
            if (
                activeRef.current &&
                utteranceRef.current === utterance
            ) {
                setSpeaking(true);
            }
        };

        utterance.onend = () => {
            if (
                activeRef.current &&
                utteranceRef.current === utterance
            ) {
                utteranceRef.current = null;
                setSpeaking(false);
            }
        };

        utterance.onerror = event => {
            if (
                !activeRef.current ||
                utteranceRef.current !== utterance
            ) return;

            utteranceRef.current = null;
            setSpeaking(false);

            if (
                event.error !== "interrupted" &&
                event.error !== "canceled"
            ) {
                setVoiceError(
                    "Unable to play the spoken answer."
                );
            }
        };

        window.speechSynthesis.speak(utterance);
    }

    useEffect(() => {
        activeRef.current = true;

        return () => {
            activeRef.current = false;

            const recognition = recognitionRef.current;

            if (recognition) {
                recognition.onstart = null;
                recognition.onresult = null;
                recognition.onerror = null;
                recognition.onend = null;

                try {
                    recognition.abort();
                } catch {
                    // Recognition already stopped.
                }

                recognitionRef.current = null;
            }

            utteranceRef.current = null;

            if ("speechSynthesis" in window) {
                window.speechSynthesis.cancel();
            }
        };
    }, []);

    return {
        recognitionSupported,
        synthesisSupported,
        listening,
        speaking,
        transcript,
        voiceError,
        startListening,
        stopListening,
        speak,
        stopSpeaking,
        clearVoiceError: () => setVoiceError("")
    };
}