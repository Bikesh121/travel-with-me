package com.example.travelplanner.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "travel_plans")
public class TravelPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String startingLocation;

    private String destination;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal budget;

    private int travelers;

    @Column(length = 1000)
    private String preferences;

    public TravelPlan() {
    }

    public TravelPlan(
            String startingLocation,
            String destination,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal budget,
            int travelers,
            String preferences) {

        this.startingLocation = startingLocation;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.budget = budget;
        this.travelers = travelers;
        this.preferences = preferences;
    }

    public Long getId() {
        return id;
    }

    public String getStartingLocation() {
        return startingLocation;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public int getTravelers() {
        return travelers;
    }

    public String getPreferences() {
        return preferences;
    }
}

