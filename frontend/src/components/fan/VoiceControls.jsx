import {
    Mic,
    MicOff,
    Volume2,
    VolumeX,
    AudioLines
} from "lucide-react";

export default function VoiceControls({
    voice,
    autoSpeak,
    onAutoSpeakChange,
    onTranscript,
    disabled = false
}) {
    return (
        <div className="voice-controls">
            <div className="voice-control-buttons">

                <button
                    type="button"
                    className={`secondary-button voice-mic-button ${
                        voice.listening ? "listening" : ""
                    }`}
                    disabled={
                        !voice.recognitionSupported ||
                        (disabled && !voice.listening)
                    }
                    aria-pressed={voice.listening}
                    onClick={() => {
                        if (voice.listening) {
                            voice.stopListening();
                        } else {
                            voice.startListening(onTranscript);
                        }
                    }}
                >
                    {voice.listening
                        ? <MicOff size={19} />
                        : <Mic size={19} />
                    }

                    {voice.listening
                        ? "Stop Listening"
                        : "Speak Question"
                    }
                </button>

                <button
                    type="button"
                    className={`secondary-button ${
                        autoSpeak ? "voice-enabled" : ""
                    }`}
                    disabled={!voice.synthesisSupported}
                    aria-pressed={autoSpeak}
                    onClick={() => {
                        if (autoSpeak) {
                            voice.stopSpeaking();
                        }

                        onAutoSpeakChange(!autoSpeak);
                    }}
                >
                    {autoSpeak
                        ? <Volume2 size={19} />
                        : <VolumeX size={19} />
                    }

                    Auto Read: {autoSpeak ? "ON" : "OFF"}
                </button>

                {voice.speaking && (
                    <button
                        type="button"
                        className="secondary-button"
                        onClick={voice.stopSpeaking}
                    >
                        <VolumeX size={18} />
                        Stop Audio
                    </button>
                )}
            </div>

            {voice.listening && (
                <div
                    className="voice-listening-status"
                    role="status"
                >
                    <div className="voice-wave">
                        <span />
                        <span />
                        <span />
                        <span />
                        <span />
                    </div>

                    <div>
                        <strong>Listening...</strong>
                        <p>
                            {voice.transcript ||
                                "Speak your cricket question now."}
                        </p>
                    </div>
                </div>
            )}

            {voice.speaking && (
                <div
                    className="voice-speaking-status"
                    role="status"
                >
                    <AudioLines size={20} />
                    Krikbuzz is reading your answer aloud.
                </div>
            )}

            {voice.voiceError && (
                <p className="error-message" role="alert">
                    {voice.voiceError}
                </p>
            )}

            {!voice.recognitionSupported && (
                <p className="table-note">
                    Voice recognition is unavailable in this
                    browser. You can still type your questions.
                </p>
            )}
        </div>
    );
}