package com.example.travelplanner.validation;

import com.example.travelplanner.dto.TravelPlanRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TripDateValidator
        implements ConstraintValidator<ValidTripDates, TravelPlanRequest> {

    @Override
    public boolean isValid(
            TravelPlanRequest request,
            ConstraintValidatorContext context) {

        if (request == null ||
                request.startDate() == null ||
                request.endDate() == null) {
            return true;
        }

        return !request.endDate().isBefore(request.startDate());
    }
}
