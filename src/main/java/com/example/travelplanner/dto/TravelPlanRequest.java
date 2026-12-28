package com.example.travelplanner.dto;

import com.example.travelplanner.validation.ValidTripDates;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

@ValidTripDates
public record TravelPlanRequest(
        @NotBlank(message = "Starting location is required")
        String startingLocation,

        @NotBlank(message = "Destination is required")
        String destination,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate,

        @NotNull(message = "Budget is required")
        @Positive(message = "Budget must be greater than zero")
        BigDecimal budget,

        @Positive(message = "Number of travelers must be greater than zero")
        int travelers,

        String preferences
) {
}

