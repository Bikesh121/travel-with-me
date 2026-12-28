package com.example.travelplanner.service;

import com.example.travelplanner.dto.TravelPlanRequest;

public interface ItineraryGenerator {

    String generate(TravelPlanRequest request);

}
