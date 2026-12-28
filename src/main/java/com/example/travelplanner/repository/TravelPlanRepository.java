package com.example.travelplanner.repository;

import com.example.travelplanner.entity.TravelPlan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TravelPlanRepository
        extends JpaRepository<TravelPlan, Long> {
}

