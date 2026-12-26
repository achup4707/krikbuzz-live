import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { registerSW } from "virtual:pwa-register";

import App from "./App.jsx";
import { AuthProvider } from "./context/AuthContext.jsx";
import "./index.css";

registerSW({
    immediate: true,

    onOfflineReady() {
        console.log("Krikbuzz Live is ready for offline use.");
    },

    onRegisteredSW(swUrl, registration) {
        console.log("Service worker registered:", swUrl);

        if (registration) {
            registration.update().catch(console.error);
        }
    },

    onRegisterError(error) {
        console.error("Service worker registration failed:", error);
    }
});

createRoot(document.getElementById("root")).render(
    <StrictMode>
        <AuthProvider>
            <App />
        </AuthProvider>
    </StrictMode>
);