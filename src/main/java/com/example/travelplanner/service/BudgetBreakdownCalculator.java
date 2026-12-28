package com.example.travelplanner.service;

import com.example.travelplanner.dto.TravelPlanRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class BudgetBreakdownCalculator {

    public Map<String, BigDecimal> calculate(TravelPlanRequest request) {

        BigDecimal totalBudget = request.budget();

        Map<String, BigDecimal> breakdown = new LinkedHashMap<>();

        breakdown.put("Transportation",
                allocate(totalBudget, 25));

        breakdown.put("Accommodation",
                allocate(totalBudget, 35));

        breakdown.put("Food",
                allocate(totalBudget, 20));

        breakdown.put("Activities and Sightseeing",
                allocate(totalBudget, 12));

        breakdown.put("Emergency Reserve",
                allocate(totalBudget, 8));

        return breakdown;
    }

    private BigDecimal allocate(BigDecimal totalBudget, int percentage) {

        return totalBudget
                .multiply(BigDecimal.valueOf(percentage))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}

