package com.example.travelplanner.controller;

import com.example.travelplanner.service.UnsplashPhotoService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/photos")
public class PhotoController {

    private final UnsplashPhotoService unsplashPhotoService;

    public PhotoController(UnsplashPhotoService unsplashPhotoService) {
        this.unsplashPhotoService = unsplashPhotoService;
    }

    @GetMapping("/search")
    public JsonNode searchPhotos(@RequestParam String query) {
        return unsplashPhotoService.searchPhotos(query);
    }
}

