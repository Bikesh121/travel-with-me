package com.example.travelplanner.controller;

import com.example.travelplanner.service.GeminiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/gemini")
public class GeminiTestController {

    private final GeminiService geminiService;

    public GeminiTestController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @GetMapping("/test")
    public Map<String, String> testGemini() {

        String response = geminiService.generateText(
                "Reply with exactly: Gemini connection successful!"
        );

        return Map.of("response", response);
    }
}

