let audioContext = null;

export async function prepareNotificationSound() {
    const AudioContext =
        window.AudioContext ||
        window.webkitAudioContext;

    if (!AudioContext) return false;

    try {
        if (!audioContext ||
            audioContext.state === "closed") {

            audioContext = new AudioContext();
        }

        if (audioContext.state === "suspended") {
            await audioContext.resume();
        }

        return audioContext.state === "running";

    } catch {
        return false;
    }
}

export function playNotificationSound(eventType) {

    if (!audioContext ||
        audioContext.state !== "running") {
        return;
    }

    const frequencies = {
        WICKET: [660, 440],
        SIX: [523, 784],
        MATCH_RESULT: [523, 659, 784]
    };

    const notes = frequencies[eventType];

    if (!notes) return;

    notes.forEach((frequency, index) => {

        const oscillator =
            audioContext.createOscillator();

        const gain =
            audioContext.createGain();

        const start =
            audioContext.currentTime + index * 0.16;

        oscillator.type = "sine";
        oscillator.frequency.value = frequency;

        gain.gain.setValueAtTime(0.001, start);

        gain.gain.exponentialRampToValueAtTime(
            0.12,
            start + 0.02
        );

        gain.gain.exponentialRampToValueAtTime(
            0.001,
            start + 0.25
        );

        oscillator.connect(gain);
        gain.connect(audioContext.destination);

        oscillator.start(start);
        oscillator.stop(start + 0.26);

        oscillator.onended = () => {
            oscillator.disconnect();
            gain.disconnect();
        };
    });
}