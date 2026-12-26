package com.krikbuzz.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class GeminiService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    @Value("${gemini.model}")
    private String model;

    @Value("${gemini.enabled:true}")
    private boolean enabled;

    @Value("${gemini.min-request-interval-ms:5000}")
    private long minRequestInterval;

    private long nextAllowedRequest = 0;

    public GeminiService(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    // Control API request frequency
    private synchronized boolean acquireRequestSlot() {

        long now = System.currentTimeMillis();

        if (now < nextAllowedRequest) {
            return false;
        }

        nextAllowedRequest = now + minRequestInterval;

        return true;
    }

    // Pause requests temporarily after rate limit errors
    private synchronized void applyCooldown() {

        nextAllowedRequest = Math.max(
                nextAllowedRequest,
                System.currentTimeMillis() + 60000
        );
    }

    public Optional<String> generateText(String prompt) {

        if (!enabled || apiKey == null || apiKey.isBlank()) {
            return Optional.empty();
        }

        if (prompt == null || prompt.isBlank()) {
            return Optional.empty();
        }

        if (!acquireRequestSlot()) {
            return Optional.empty();
        }

        try {

            String url = apiUrl + "/models/"
                    + model + ":generateContent";

            Map<String, Object> requestBody = Map.of(

                    "contents", List.of(
                            Map.of(
                                    "parts", List.of(
                                            Map.of("text", prompt)
                                    )
                            )
                    ),

                    "generationConfig", Map.of(
                            "temperature", 0.3,
                            "maxOutputTokens", 512
                    )
            );

            String json = objectMapper
                    .writeValueAsString(requestBody);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey)
                    .timeout(Duration.ofSeconds(10))
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 429) {

                applyCooldown();

                System.out.println("GEMINI RATE LIMIT REACHED");

                return Optional.empty();
            }

            if (response.statusCode() != 200) {

                System.out.println(
                        "GEMINI API ERROR: HTTP "
                                + response.statusCode()
                );

                return Optional.empty();
            }

            JsonNode root = objectMapper.readTree(response.body());

            JsonNode parts = root.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts");

            StringBuilder result = new StringBuilder();

            for (JsonNode part : parts) {

                if (!part.path("thought").asBoolean(false)
                        && part.has("text")) {

                    result.append(part.path("text").asText());
                }
            }

            String text = result.toString().strip();

            if (text.isEmpty()) {
                return Optional.empty();
            }

            System.out.println("GEMINI RESPONSE RECEIVED");

            return Optional.of(text);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            return Optional.empty();

        } catch (Exception e) {

            System.out.println(
                    "GEMINI REQUEST FAILED: "
                            + e.getClass().getSimpleName()
            );

            return Optional.empty();
        }
    }
}