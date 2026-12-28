package com.example.travelplanner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";

    private final RestClient restClient;
    private final String apiKey;
    private final ObjectMapper objectMapper;

    public GeminiService(
            @Value("${gemini.api.key}") String apiKey
    ) {
        this.apiKey = apiKey;
        this.objectMapper = new ObjectMapper();

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(Duration.ofSeconds(60));

        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .build();
    }

    public String generateText(String prompt) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Gemini API key is missing."
            );
        }

        Map<String, Object> requestBody = Map.of(
                "contents",
                List.of(
                        Map.of(
                                "parts",
                                List.of(
                                        Map.of("text", prompt)
                                )
                        )
                )
        );

        String responseBody = restClient.post()
                .uri(API_URL)
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);

        try {
            JsonNode response =
                    objectMapper.readTree(responseBody);

            if (!response.has("candidates")
                    || response.get("candidates").isEmpty()) {

                throw new IllegalStateException(
                        "Gemini returned no generated response: "
                                + responseBody
                );
            }

            JsonNode candidate = response.get("candidates").get(0);

// Check whether Gemini completed generation normally
            String finishReason = candidate
                    .path("finishReason")
                    .asText("UNKNOWN");

            System.out.println("Gemini Finish Reason: " + finishReason);

// Reject incomplete or interrupted responses
            if (!"STOP".equals(finishReason)) {
                throw new IllegalStateException(
                        "Gemini generation did not finish normally. Reason: "
                                + finishReason
                );
            }

// Extract all generated text parts
            JsonNode parts = candidate
                    .path("content")
                    .path("parts");

            StringBuilder generatedText = new StringBuilder();

            for (JsonNode part : parts) {
                if (part.has("text")) {
                    generatedText.append(part.get("text").asText());
                }
            }

            if (generatedText.isEmpty()) {
                throw new IllegalStateException(
                        "Gemini returned empty generated text."
                );
            }

            return generatedText.toString();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to process Gemini response: "
                            + e.getMessage(),
                    e
            );
        }
    }
}
