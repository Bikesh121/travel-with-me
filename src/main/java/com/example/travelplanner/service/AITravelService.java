package com.example.travelplanner.service;

import com.example.travelplanner.dto.ItineraryResult;
import com.example.travelplanner.dto.TravelPlanRequest;
import org.springframework.stereotype.Service;

@Service
public class AITravelService {

    private final RuleBasedItineraryGenerator itineraryGenerator;
    private final GeminiService geminiService;

    public AITravelService(
            RuleBasedItineraryGenerator itineraryGenerator,
            GeminiService geminiService
    ) {
        this.itineraryGenerator = itineraryGenerator;
        this.geminiService = geminiService;
    }

    public ItineraryResult generateItinerary(TravelPlanRequest request) {

        String originalItinerary = itineraryGenerator.generate(request);


        String prompt = """
        You are an expert AI travel planner.

        Improve and personalize the following Java-generated travel itinerary.

        STRICT INSTRUCTIONS:

        1. Preserve the starting location and destination exactly.
        2. Preserve the start date, end date, and total trip duration.
        3. Preserve the total budget and number of travelers exactly.
        4. Preserve the daily budget per traveler exactly.
        5. Preserve the budget category exactly.
        6. Preserve the entire ESTIMATED BUDGET BREAKDOWN section.
        7. Do not change, recalculate, remove, or add amounts to the budget breakdown.
        8. Never invent exact transportation, hotel, food, or activity prices.
        9. Clearly understand that budget allocations are estimates, not confirmed market prices.
        10. Keep the Morning, Afternoon, and Evening structure for every day.
        11. Respect the user's travel preferences.
        12. Suggest practical, interesting, and destination-relevant activities.
        13. Avoid inventing guaranteed opening hours or availability.
        14. Do not claim that activities, hotels, or transportation are booked.
        15. You may improve descriptions and organization, but do not alter factual travel details.
        16. Return a clean, readable itinerary.
        17. Do not add a new budget breakdown or conflicting budget figures.

        Original itinerary:
        """ + originalItinerary;


        try {
            String improvedItinerary = geminiService.generateText(prompt);

            // Validate Gemini itinerary before accepting it
            if (!isCompleteItinerary(originalItinerary, improvedItinerary)) {

                System.err.println(
                        "Gemini returned an incomplete itinerary. Using rule-based fallback."
                );

                return new ItineraryResult(
                        originalItinerary,
                        "Rule-Based Fallback"
                );
            }

            improvedItinerary = preserveBudgetBreakdown(
                    originalItinerary,
                    improvedItinerary
            );

            if (improvedItinerary != null && !improvedItinerary.isBlank()) {
                return new ItineraryResult(
                        improvedItinerary,
                        "Gemini AI"
                );
            }

        } catch (Exception e) {
            System.err.println("Gemini failed. Using rule-based fallback.");
            System.err.println(e.getMessage());
        }

        return new ItineraryResult(
                originalItinerary,
                "Rule-Based Fallback"
        );
    }

    private String preserveBudgetBreakdown(
            String originalItinerary,
            String improvedItinerary
    ) {
        String budgetHeader = "========== ESTIMATED BUDGET BREAKDOWN ==========";
        String preferencesHeader = "Travel Preferences:";

        int originalStart = originalItinerary.indexOf(budgetHeader);
        int originalEnd = originalItinerary.indexOf(
                preferencesHeader,
                originalStart
        );

        if (originalStart == -1 || originalEnd == -1) {
            return improvedItinerary;
        }

        String originalBudgetSection = originalItinerary.substring(
                originalStart,
                originalEnd
        ).trim();

        int improvedStart = improvedItinerary.indexOf(budgetHeader);
        int improvedEnd = improvedItinerary.indexOf(
                preferencesHeader,
                improvedStart
        );

        if (improvedStart != -1 && improvedEnd != -1) {
            return improvedItinerary.substring(0, improvedStart)
                    + originalBudgetSection
                    + "\n\n"
                    + improvedItinerary.substring(improvedEnd);
        }

        int insertPosition = improvedItinerary.indexOf(preferencesHeader);

        if (insertPosition == -1) {
            insertPosition = improvedItinerary.indexOf(
                    "========== DAILY PLAN =========="
            );
        }

        if (insertPosition != -1) {
            return improvedItinerary.substring(0, insertPosition)
                    + originalBudgetSection
                    + "\n\n"
                    + improvedItinerary.substring(insertPosition);
        }

        return improvedItinerary + "\n\n" + originalBudgetSection;
    }


    private boolean isCompleteItinerary(
            String originalItinerary,
            String improvedItinerary
    ) {

        if (improvedItinerary == null || improvedItinerary.isBlank()) {
            return false;
        }

        // Find all days in the original itinerary
        java.util.regex.Pattern dayPattern =
                java.util.regex.Pattern.compile(
                        "Day\\s+\\d+\\s+\\([^)]+\\):"
                );

        java.util.regex.Matcher originalMatcher =
                dayPattern.matcher(originalItinerary);

        java.util.regex.Matcher improvedMatcher =
                dayPattern.matcher(improvedItinerary);

        int originalDays = 0;
        int improvedDays = 0;

        while (originalMatcher.find()) {
            originalDays++;
        }

        while (improvedMatcher.find()) {
            improvedDays++;
        }

        // Check whether all expected days exist
        if (originalDays == 0 || improvedDays != originalDays) {
            return false;
        }

        // Separate Gemini response into individual days
        java.util.List<String> dayBlocks =
                new java.util.ArrayList<>();

        improvedMatcher = dayPattern.matcher(improvedItinerary);

        java.util.List<Integer> dayPositions =
                new java.util.ArrayList<>();

        while (improvedMatcher.find()) {
            dayPositions.add(improvedMatcher.start());
        }

        for (int i = 0; i < dayPositions.size(); i++) {

            int start = dayPositions.get(i);

            int end = i + 1 < dayPositions.size()
                    ? dayPositions.get(i + 1)
                    : improvedItinerary.length();

            dayBlocks.add(
                    improvedItinerary.substring(start, end)
            );
        }

        // Required sections for every day
        String[] requiredSections = {
                "Morning",
                "Afternoon",
                "Evening",
                "Budget Suggestion"
        };

        for (String dayBlock : dayBlocks) {

            for (String section : requiredSections) {

                String regex =
                        "(?im)^\\s*\\*{0,2}"
                                + java.util.regex.Pattern.quote(section)
                                + "\\*{0,2}\\s*:";

                if (!java.util.regex.Pattern
                        .compile(regex)
                        .matcher(dayBlock)
                        .find()) {

                    System.err.println(
                            "Missing section: " + section
                    );

                    return false;
                }
            }
        }

        return true;
    }

}
