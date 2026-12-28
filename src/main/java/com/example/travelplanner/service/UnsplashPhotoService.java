package com.example.travelplanner.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class UnsplashPhotoService {

    private final RestClient restClient;
    private final String accessKey;

    public UnsplashPhotoService(
            RestClient.Builder restClientBuilder,
            @Value("${unsplash.access-key}") String accessKey
    ) {
        this.restClient = restClientBuilder
                .baseUrl("https://api.unsplash.com")
                .build();

        this.accessKey = accessKey;
    }

    public JsonNode searchPhotos(String query) {

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search/photos")
                        .queryParam("query", query)
                        .queryParam("per_page", 5)
                        .build())
                .header("Authorization", "Client-ID " + accessKey)
                .retrieve()
                .body(JsonNode.class);
    }
}

