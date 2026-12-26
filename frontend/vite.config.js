import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import { VitePWA } from "vite-plugin-pwa";

export default defineConfig({
  plugins: [
    react(),

    VitePWA({
      strategies: "injectManifest",
      srcDir: "src",
      filename: "sw.js",

      registerType: "autoUpdate",

      injectManifest: {
        globPatterns: [
          "**/*.{js,css,html,ico,png,svg,woff2}"
        ],
        maximumFileSizeToCacheInBytes: 5 * 1024 * 1024
      },

      manifest: {
        id: "/",
        name: "Krikbuzz Live - Cricket Match Centre",
        short_name: "Krikbuzz",
        description: "Live simulated cricket scores, AI analysis, predictions and offline scorecards.",

        theme_color: "#0b1422",
        background_color: "#0b1422",

        display: "standalone",
        orientation: "any",

        start_url: "/",
        scope: "/",

        icons: [
          {
            src: "/icons/icon-192.png",
            sizes: "192x192",
            type: "image/png",
            purpose: "any"
          },
          {
            src: "/icons/icon-512.png",
            sizes: "512x512",
            type: "image/png",
            purpose: "any"
          },
          {
            src: "/icons/icon-maskable-512.png",
            sizes: "512x512",
            type: "image/png",
            purpose: "maskable"
          }
        ]
      },

      devOptions: {
        enabled: false
      }
    })
  ]
});