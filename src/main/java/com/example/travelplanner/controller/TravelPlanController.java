package com.example.travelplanner.controller;

import com.example.travelplanner.dto.ItineraryResult;
import com.example.travelplanner.dto.TravelPlanRequest;
import com.example.travelplanner.entity.TravelPlan;
import com.example.travelplanner.repository.TravelPlanRepository;
import com.example.travelplanner.service.AITravelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/trips")
public class TravelPlanController {

    private final TravelPlanRepository travelPlanRepository;
    private final AITravelService aiTravelService;

    public TravelPlanController(
            TravelPlanRepository travelPlanRepository,
            AITravelService aiTravelService) {

        this.travelPlanRepository = travelPlanRepository;
        this.aiTravelService = aiTravelService;
    }

    @PostMapping("/plan")
    public Map<String, Object> createTravelPlan(
            @Valid @RequestBody TravelPlanRequest request) {

        TravelPlan travelPlan = new TravelPlan(
                request.startingLocation(),
                request.destination(),
                request.startDate(),
                request.endDate(),
                request.budget(),
                request.travelers(),
                request.preferences()
        );

        TravelPlan savedPlan = travelPlanRepository.save(travelPlan);

        ItineraryResult result = aiTravelService.generateItinerary(request);

        return Map.of(
                "message", "Travel plan saved successfully!",
                "id", savedPlan.getId(),
                "travelDetails", savedPlan,
                "itinerary", result.itinerary(),
                "generatedBy", result.generatedBy()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors = new HashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        exception.getBindingResult().getGlobalErrors().forEach(error ->
                errors.put("dates", error.getDefaultMessage())
        );

        return errors;
    }
}
