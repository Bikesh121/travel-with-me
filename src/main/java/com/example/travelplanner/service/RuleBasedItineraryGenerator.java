package com.example.travelplanner.service;

import com.example.travelplanner.model.Activity;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.LinkedHashMap;
import com.example.travelplanner.dto.TravelPlanRequest;
import org.springframework.stereotype.Component;

@Component
public class RuleBasedItineraryGenerator implements ItineraryGenerator {

    private final BudgetBreakdownCalculator budgetBreakdownCalculator;

    public RuleBasedItineraryGenerator(
            BudgetBreakdownCalculator budgetBreakdownCalculator) {
        this.budgetBreakdownCalculator = budgetBreakdownCalculator;
    }

    @Override
    public String generate(TravelPlanRequest request) {
        long totalDays = java.time.temporal.ChronoUnit.DAYS.between(
                request.startDate(),
                request.endDate()
        ) + 1;

        double dailyBudgetPerTraveler = request.budget().doubleValue()
                / (request.travelers() * totalDays);

        String budgetCategory;

        if (dailyBudgetPerTraveler <= 1500) {
            budgetCategory = "low";
        } else if (dailyBudgetPerTraveler <= 4000) {
            budgetCategory = "moderate";
        } else {
            budgetCategory = "high";
        }

        String budgetSuggestion;

        if (budgetCategory.equals("low")) {
            budgetSuggestion = "Choose free attractions, public places, and affordable local food.";
        }
        else if (budgetCategory.equals("moderate")) {
            budgetSuggestion = "Enjoy popular attractions and reasonably priced restaurants.";
        }
        else {
            budgetSuggestion = "Consider premium experiences, guided tours, and fine dining.";
        }

        String preferences = request.preferences() == null
                ? ""
                : request.preferences().toLowerCase();
        boolean hasAdventure = preferences.contains("adventure");
        boolean hasNature = preferences.contains("nature");
        boolean hasCulture = preferences.contains("culture");
        boolean hasSightseeing = preferences.contains("sightseeing");

        List<String> preferenceOrder = new java.util.ArrayList<>();

        // Add selected preferences first
        if (hasNature) {
            preferenceOrder.add("nature");
        }

        if (hasSightseeing) {
            preferenceOrder.add("sightseeing");
        }

        if (hasCulture) {
            preferenceOrder.add("culture");
        }

        if (hasAdventure) {
            preferenceOrder.add("adventure");
        }

        // Add remaining preferences as fallback
        if (!hasSightseeing) {
            preferenceOrder.add("sightseeing");
        }

        if (!hasCulture) {
            preferenceOrder.add("culture");
        }

        if (!hasNature) {
            preferenceOrder.add("nature");
        }

        if (!hasAdventure) {
            preferenceOrder.add("adventure");
        }

        String destination = request.destination() == null
                ? ""
                : request.destination().trim().toLowerCase();

        // Activity collections for the selected destination
        Set<String> morningActivities = new LinkedHashSet<>();
        Set<String> afternoonActivities = new LinkedHashSet<>();
        Set<String> eveningActivities = new LinkedHashSet<>();

        // Separate activity collections by preference
        Map<String, Set<Activity>> morningActivitiesByPreference = new LinkedHashMap<>();
        Map<String, Set<Activity>> afternoonActivitiesByPreference = new LinkedHashMap<>();
        Map<String, Set<Activity>> eveningActivitiesByPreference = new LinkedHashMap<>();

        for (String preference : preferenceOrder) {
            morningActivitiesByPreference.put(preference, new LinkedHashSet<>());
            afternoonActivitiesByPreference.put(preference, new LinkedHashSet<>());
            eveningActivitiesByPreference.put(preference, new LinkedHashSet<>());
        }

        if (destination.equals("pokhara")) {

            if (morningActivitiesByPreference.containsKey("adventure")) {

                morningActivitiesByPreference.get("adventure").add(
                        new Activity("Enjoy paragliding over the beautiful Pokhara valley.",
                                "Pokhara Valley", "Paragliding"));

                morningActivitiesByPreference.get("adventure").add(
                        new Activity("Experience an exciting zipline adventure.",
                                "Pokhara", "Ziplining"));

                morningActivitiesByPreference.get("adventure").add(
                        new Activity("Go hiking around the hills of Pokhara.",
                                "Pokhara Hills", "Hiking"));

                morningActivitiesByPreference.get("adventure").add(
                        new Activity("Try an exciting ultralight flight over Pokhara.",
                                "Pokhara Valley", "Ultralight Flight"));

                morningActivitiesByPreference.get("adventure").add(
                        new Activity("Explore the hiking trails around Sarangkot.",
                                "Sarangkot", "Hiking"));

                morningActivitiesByPreference.get("adventure").add(
                        new Activity("Experience an adventurous mountain biking ride.",
                                "Pokhara", "Mountain Biking"));

                afternoonActivitiesByPreference.get("adventure").add(
                        new Activity("Enjoy boating at Phewa Lake.",
                                "Phewa Lake", "Boating"));

                afternoonActivitiesByPreference.get("adventure").add(
                        new Activity("Try mountain biking around Pokhara.",
                                "Pokhara", "Mountain Biking"));

                afternoonActivitiesByPreference.get("adventure").add(
                        new Activity("Experience other outdoor adventure activities.",
                                "Pokhara", "Outdoor Adventure"));

                afternoonActivitiesByPreference.get("adventure").add(
                        new Activity("Go kayaking on Phewa Lake.",
                                "Phewa Lake", "Kayaking"));

                afternoonActivitiesByPreference.get("adventure").add(
                        new Activity("Explore the caves around Pokhara.",
                                "Pokhara Caves", "Cave Exploration"));

                afternoonActivitiesByPreference.get("adventure").add(
                        new Activity("Enjoy a challenging hike to a nearby viewpoint.",
                                "Pokhara", "Viewpoint Hiking"));

                eveningActivitiesByPreference.get("adventure")
                        .add(new Activity(
                                "Take a relaxing walk around Pokhara Lakeside.",
                                "Pokhara",
                                "Adventure"
                        ));

                eveningActivitiesByPreference.get("adventure")
                        .add(new Activity(
                                "Relax after an adventurous day.",
                                "Pokhara",
                                "Adventure"
                        ));

                eveningActivitiesByPreference.get("adventure")
                        .add(new Activity(
                                "Enjoy outdoor activities near Phewa Lake.",
                                "Pokhara",
                                "Adventure"
                        ));

                eveningActivitiesByPreference.get("adventure")
                        .add(new Activity(
                                "Enjoy an evening walk along Phewa Lake.",
                                "Pokhara",
                                "Adventure"
                        ));

                eveningActivitiesByPreference.get("adventure")
                        .add(new Activity(
                                "Explore the local night market atmosphere.",
                                "Pokhara",
                                "Adventure"
                        ));

                eveningActivitiesByPreference.get("adventure")
                        .add(new Activity(
                                "Enjoy a peaceful evening after outdoor adventures.",
                                "Pokhara",
                                "Adventure"
                        ));
            }

            if (morningActivitiesByPreference.containsKey("nature")) {

                morningActivitiesByPreference.get("nature").add(
                        new Activity("Visit Sarangkot and enjoy the beautiful sunrise.",
                                "Sarangkot", "Sunrise Viewing"));

                morningActivitiesByPreference.get("nature").add(
                        new Activity("Explore the World Peace Pagoda.",
                                "World Peace Pagoda", "Nature Exploration"));

                morningActivitiesByPreference.get("nature").add(
                        new Activity("Enjoy the natural beauty of Begnas Lake.",
                                "Begnas Lake", "Lake Viewing"));

                morningActivitiesByPreference.get("nature").add(
                        new Activity("Take a peaceful walk around Rupa Lake.",
                                "Rupa Lake", "Walking"));

                morningActivitiesByPreference.get("nature").add(
                        new Activity("Explore the green hills surrounding Pokhara.",
                                "Pokhara Hills", "Nature Exploration"));

                morningActivitiesByPreference.get("nature").add(
                        new Activity("Enjoy the mountain scenery from Pumdikot.",
                                "Pumdikot", "Mountain Viewing"));

                afternoonActivitiesByPreference.get("nature").add(
                        new Activity("Visit Davis Falls.",
                                "Davis Falls", "Waterfall Visit"));

                afternoonActivitiesByPreference.get("nature").add(
                        new Activity("Explore the surroundings of Phewa Lake.",
                                "Phewa Lake", "Nature Exploration"));

                afternoonActivitiesByPreference.get("nature").add(
                        new Activity("Discover the beauty of the Seti River Gorge.",
                                "Seti River Gorge", "Gorge Exploration"));

                afternoonActivitiesByPreference.get("nature").add(
                        new Activity("Explore the peaceful surroundings of Matepani Gumba.",
                                "Matepani Gumba", "Nature Exploration"));

                afternoonActivitiesByPreference.get("nature").add(
                        new Activity("Visit the beautiful surroundings of Kahun Danda.",
                                "Kahun Danda", "Nature Viewing"));

                afternoonActivitiesByPreference.get("nature").add(
                        new Activity("Enjoy the natural scenery around the lakes.",
                                "Pokhara", "Lake Scenery"));

                eveningActivitiesByPreference.get("nature").add(new Activity(
                        "Enjoy the peaceful atmosphere near Phewa Lake.",
                        "Pokhara", "Nature Exploration"
                ));

                eveningActivitiesByPreference.get("nature").add(new Activity(
                        "Watch the sunset over the Annapurna range.",
                        "Pokhara", "Nature Exploration"
                ));

                eveningActivitiesByPreference.get("nature").add(new Activity(
                        "Relax and enjoy the natural surroundings.",
                        "Pokhara", "Nature Exploration"
                ));

                eveningActivitiesByPreference.get("nature").add(new Activity(
                        "Take a relaxing walk around Pokhara Lakeside.",
                        "Pokhara", "Nature Exploration"
                ));

                eveningActivitiesByPreference.get("nature").add(new Activity(
                        "Enjoy the evening mountain views.",
                        "Pokhara", "Nature Exploration"
                ));

                eveningActivitiesByPreference.get("nature").add(new Activity(
                        "Spend a peaceful evening near Begnas Lake.",
                        "Pokhara", "Nature Exploration"
                ));
            }

            if (morningActivitiesByPreference.containsKey("culture")) {

                morningActivitiesByPreference.get("culture").add(
                        new Activity("Visit Bindhyabasini Temple.",
                                "Bindhyabasini Temple", "Temple Visit"));

                morningActivitiesByPreference.get("culture").add(
                        new Activity("Explore the Tal Barahi Temple.",
                                "Tal Barahi Temple", "Temple Exploration"));

                morningActivitiesByPreference.get("culture").add(
                        new Activity("Discover the cultural heritage of Pokhara.",
                                "Pokhara", "Cultural Learning"));

                morningActivitiesByPreference.get("culture").add(
                        new Activity("Visit the historic Bhadrakali Temple.",
                                "Bhadrakali Temple", "Temple Visit"));

                morningActivitiesByPreference.get("culture").add(
                        new Activity("Explore the traditional architecture of Pokhara.",
                                "Pokhara", "Architecture Exploration"));

                morningActivitiesByPreference.get("culture").add(
                        new Activity("Learn about the cultural heritage of the Gurung community.",
                                "Pokhara", "Gurung Cultural Learning"));

                afternoonActivitiesByPreference.get("culture").add(
                        new Activity("Explore the Old Bazaar of Pokhara.",
                                "Old Bazaar", "Heritage Exploration"));

                afternoonActivitiesByPreference.get("culture").add(
                        new Activity("Visit the International Mountain Museum.",
                                "International Mountain Museum", "Museum Visit"));

                afternoonActivitiesByPreference.get("culture").add(
                        new Activity("Learn about local traditions and culture.",
                                "Pokhara", "Cultural Learning"));

                afternoonActivitiesByPreference.get("culture").add(
                        new Activity("Explore traditional shops in the old market.",
                                "Old Bazaar", "Traditional Shopping"));

                afternoonActivitiesByPreference.get("culture").add(
                        new Activity("Discover the history of the local communities.",
                                "Pokhara", "Local History Learning"));

                afternoonActivitiesByPreference.get("culture").add(
                        new Activity("Explore the cultural exhibits of Pokhara.",
                                "Pokhara", "Cultural Exhibition"));

                eveningActivitiesByPreference.get("culture").add(new Activity(
                        "Experience local food and traditions.",
                        "Pokhara", "Cultural Exploration"
                ));

                eveningActivitiesByPreference.get("culture").add(new Activity(
                        "Enjoy traditional Nepali cuisine.",
                        "Pokhara", "Cultural Exploration"
                ));

                eveningActivitiesByPreference.get("culture").add(new Activity(
                        "Explore the cultural atmosphere of Lakeside.",
                        "Pokhara", "Cultural Exploration"
                ));

                eveningActivitiesByPreference.get("culture").add(new Activity(
                        "Taste traditional Newari and Nepali dishes.",
                        "Pokhara", "Cultural Exploration"
                ));

                eveningActivitiesByPreference.get("culture").add(new Activity(
                        "Enjoy a cultural evening with local music.",
                        "Pokhara", "Cultural Exploration"
                ));

                eveningActivitiesByPreference.get("culture").add(new Activity(
                        "Explore local handicraft shops.",
                        "Pokhara", "Cultural Exploration"
                ));
            }

            if (morningActivitiesByPreference.containsKey("sightseeing")) {

                morningActivitiesByPreference.get("sightseeing").add(
                        new Activity("Explore the World Peace Pagoda.",
                                "World Peace Pagoda", "Sightseeing"));

                morningActivitiesByPreference.get("sightseeing").add(
                        new Activity("Visit Sarangkot viewpoint.",
                                "Sarangkot", "Viewpoint Visit"));

                morningActivitiesByPreference.get("sightseeing").add(
                        new Activity("Discover the beauty of Phewa Lake.",
                                "Phewa Lake", "Lake Sightseeing"));

                morningActivitiesByPreference.get("sightseeing").add(
                        new Activity("Visit the Tal Barahi Temple.",
                                "Tal Barahi Temple", "Temple Sightseeing"));

                morningActivitiesByPreference.get("sightseeing").add(
                        new Activity("Explore Bindhyabasini Temple.",
                                "Bindhyabasini Temple", "Temple Sightseeing"));

                morningActivitiesByPreference.get("sightseeing").add(
                        new Activity("Discover the panoramic views from Pumdikot.",
                                "Pumdikot", "Panoramic Viewing"));

                afternoonActivitiesByPreference.get("sightseeing").add(
                        new Activity("Visit Gupteshwor Cave.",
                                "Gupteshwor Cave", "Cave Sightseeing"));

                afternoonActivitiesByPreference.get("sightseeing").add(
                        new Activity("Explore Davis Falls.",
                                "Davis Falls", "Waterfall Sightseeing"));

                afternoonActivitiesByPreference.get("sightseeing").add(
                        new Activity("Visit the International Mountain Museum.",
                                "International Mountain Museum", "Museum Sightseeing"));

                afternoonActivitiesByPreference.get("sightseeing").add(
                        new Activity("Explore the Old Bazaar of Pokhara.",
                                "Old Bazaar", "Heritage Sightseeing"));

                afternoonActivitiesByPreference.get("sightseeing").add(
                        new Activity("Visit Mahendra Cave.",
                                "Mahendra Cave", "Cave Sightseeing"));

                afternoonActivitiesByPreference.get("sightseeing").add(
                        new Activity("Discover the Seti River Gorge.",
                                "Seti River Gorge", "Gorge Sightseeing"));

                eveningActivitiesByPreference.get("sightseeing").add(new Activity(
                        "Explore Pokhara Lakeside.",
                        "Pokhara", "Sightseeing"
                ));

                eveningActivitiesByPreference.get("sightseeing").add(new Activity(
                        "Enjoy the beautiful mountain views.",
                        "Pokhara", "Sightseeing"
                ));

                eveningActivitiesByPreference.get("sightseeing").add(new Activity(
                        "Take an evening walk near Phewa Lake.",
                        "Pokhara", "Sightseeing"
                ));

                eveningActivitiesByPreference.get("sightseeing").add(new Activity(
                        "Watch the sunset over Phewa Lake.",
                        "Pokhara", "Sightseeing"
                ));

                eveningActivitiesByPreference.get("sightseeing").add(new Activity(
                        "Enjoy the evening atmosphere around Barahi Chowk.",
                        "Pokhara", "Sightseeing"
                ));

                eveningActivitiesByPreference.get("sightseeing").add(new Activity(
                        "Take a relaxing walk along the lakeside promenade.",
                        "Pokhara", "Sightseeing"
                ));
            }
        }
        if (destination.equals("kathmandu")) {


            if (morningActivitiesByPreference.containsKey("adventure")) {

                morningActivitiesByPreference.get("adventure").add(
                        new Activity("Enjoy a hike to a nearby viewpoint around Kathmandu.",
                                "Kathmandu", "Viewpoint Hiking"));

                morningActivitiesByPreference.get("adventure").add(
                        new Activity("Explore the hiking trails of Shivapuri.",
                                "Shivapuri", "Hiking"));

                morningActivitiesByPreference.get("adventure").add(
                        new Activity("Experience a sunrise hike around Nagarkot.",
                                "Nagarkot", "Sunrise Hiking"));

                morningActivitiesByPreference.get("adventure").add(
                        new Activity("Go hiking through the trails of Nagarjun Forest.",
                                "Nagarjun Forest", "Forest Hiking"));

                morningActivitiesByPreference.get("adventure").add(
                        new Activity("Explore the hills around Chandragiri.",
                                "Chandragiri", "Hill Hiking"));

                morningActivitiesByPreference.get("adventure").add(
                        new Activity("Enjoy an adventurous hike around Phulchowki.",
                                "Phulchowki", "Hiking"));

                afternoonActivitiesByPreference.get("adventure").add(
                        new Activity("Explore hiking trails around Shivapuri.",
                                "Shivapuri", "Hiking"));

                afternoonActivitiesByPreference.get("adventure").add(
                        new Activity("Enjoy the cable car experience at Chandragiri.",
                                "Chandragiri", "Cable Car Ride"));

                afternoonActivitiesByPreference.get("adventure").add(
                        new Activity("Try mountain biking on suitable trails around Kathmandu.",
                                "Kathmandu", "Mountain Biking"));

                afternoonActivitiesByPreference.get("adventure").add(
                        new Activity("Explore the trails around Kakani.",
                                "Kakani", "Trail Exploration"));

                afternoonActivitiesByPreference.get("adventure").add(
                        new Activity("Enjoy an outdoor adventure around Nagarkot.",
                                "Nagarkot", "Outdoor Adventure"));

                afternoonActivitiesByPreference.get("adventure").add(
                        new Activity("Discover the hiking routes around Sundarijal.",
                                "Sundarijal", "Hiking"));

                eveningActivitiesByPreference.get("adventure").add(new Activity(
                        "Enjoy an active evening walk around the city.",
                        "Kathmandu", "Adventure"
                ));

                eveningActivitiesByPreference.get("adventure").add(new Activity(
                        "Take a relaxing walk after a day of adventure.",
                        "Kathmandu", "Adventure"
                ));

                eveningActivitiesByPreference.get("adventure").add(new Activity(
                        "Explore the evening atmosphere around Thamel.",
                        "Kathmandu", "Adventure"
                ));

                eveningActivitiesByPreference.get("adventure").add(new Activity(
                        "Enjoy the city views from a nearby hill.",
                        "Kathmandu", "Adventure"
                ));

                eveningActivitiesByPreference.get("adventure").add(new Activity(
                        "Relax after an adventurous hiking day.",
                        "Kathmandu", "Adventure"
                ));

                eveningActivitiesByPreference.get("adventure").add(new Activity(
                        "Take an evening stroll around a peaceful park.",
                        "Kathmandu", "Adventure"
                ));
            }


            if (morningActivitiesByPreference.containsKey("nature")) {

                morningActivitiesByPreference.get("nature").add(
                        new Activity("Enjoy a peaceful morning hike through Shivapuri National Park.",
                                "Shivapuri National Park", "Nature Hiking"));

                morningActivitiesByPreference.get("nature").add(
                        new Activity("Visit the beautiful Garden of Dreams.",
                                "Garden of Dreams", "Garden Visit"));

                morningActivitiesByPreference.get("nature").add(
                        new Activity("Explore the green surroundings of Nagarjun Forest.",
                                "Nagarjun Forest", "Nature Exploration"));

                morningActivitiesByPreference.get("nature").add(
                        new Activity("Enjoy the natural scenery around Nagarkot.",
                                "Nagarkot", "Nature Viewing"));

                morningActivitiesByPreference.get("nature").add(
                        new Activity("Explore the peaceful trails of Phulchowki.",
                                "Phulchowki", "Nature Hiking"));

                morningActivitiesByPreference.get("nature").add(
                        new Activity("Enjoy the fresh air around Taudaha Lake.",
                                "Taudaha Lake", "Lake Viewing"));

                afternoonActivitiesByPreference.get("nature").add(
                        new Activity("Visit the peaceful surroundings of Godavari Botanical Garden.",
                                "Godavari Botanical Garden", "Garden Exploration"));

                afternoonActivitiesByPreference.get("nature").add(
                        new Activity("Explore the natural beauty of Shivapuri National Park.",
                                "Shivapuri National Park", "Nature Exploration"));

                afternoonActivitiesByPreference.get("nature").add(
                        new Activity("Visit Taudaha Lake and observe its birdlife.",
                                "Taudaha Lake", "Bird Watching"));

                afternoonActivitiesByPreference.get("nature").add(
                        new Activity("Explore the green landscapes around Kakani.",
                                "Kakani", "Landscape Viewing"));

                afternoonActivitiesByPreference.get("nature").add(
                        new Activity("Enjoy the scenic surroundings of Chandragiri Hills.",
                                "Chandragiri Hills", "Nature Viewing"));

                afternoonActivitiesByPreference.get("nature").add(
                        new Activity("Discover the natural beauty around Sundarijal.",
                                "Sundarijal", "Nature Exploration"));

                eveningActivitiesByPreference.get("nature").add(new Activity(
                        "Enjoy the peaceful atmosphere of the Garden of Dreams.",
                        "Kathmandu", "Nature Exploration"
                ));

                eveningActivitiesByPreference.get("nature").add(new Activity(
                        "Watch the sunset from Nagarkot.",
                        "Kathmandu", "Nature Exploration"
                ));

                eveningActivitiesByPreference.get("nature").add(new Activity(
                        "Take a relaxing walk through a nearby green space.",
                        "Kathmandu", "Nature Exploration"
                ));

                eveningActivitiesByPreference.get("nature").add(new Activity(
                        "Enjoy the evening scenery around Taudaha Lake.",
                        "Kathmandu", "Nature Exploration"
                ));

                eveningActivitiesByPreference.get("nature").add(new Activity(
                        "Relax and enjoy the natural surroundings.",
                        "Kathmandu", "Nature Exploration"
                ));

                eveningActivitiesByPreference.get("nature").add(new Activity(
                        "Enjoy the fresh evening air around the Kathmandu Valley.",
                        "Kathmandu", "Nature Exploration"
                ));
            }


            if (morningActivitiesByPreference.containsKey("culture")) {

                morningActivitiesByPreference.get("culture").add(
                        new Activity("Visit the sacred Pashupatinath Temple.",
                                "Pashupatinath Temple", "Temple Visit"));

                morningActivitiesByPreference.get("culture").add(
                        new Activity("Explore the historic Kathmandu Durbar Square.",
                                "Kathmandu Durbar Square", "Heritage Exploration"));

                morningActivitiesByPreference.get("culture").add(
                        new Activity("Visit the ancient Swayambhunath Stupa.",
                                "Swayambhunath Stupa", "Stupa Visit"));

                morningActivitiesByPreference.get("culture").add(
                        new Activity("Discover the cultural heritage of Boudhanath Stupa.",
                                "Boudhanath Stupa", "Cultural Learning"));

                morningActivitiesByPreference.get("culture").add(
                        new Activity("Explore the traditional architecture of Patan.",
                                "Patan", "Architecture Exploration"));

                morningActivitiesByPreference.get("culture").add(
                        new Activity("Visit the historic streets of Bhaktapur.",
                                "Bhaktapur", "Heritage Exploration"));

                afternoonActivitiesByPreference.get("culture").add(
                        new Activity("Explore the traditional courtyards of Kathmandu Durbar Square.",
                                "Kathmandu Durbar Square", "Heritage Exploration"));

                afternoonActivitiesByPreference.get("culture").add(
                        new Activity("Visit the Patan Museum.",
                                "Patan Museum", "Museum Visit"));

                afternoonActivitiesByPreference.get("culture").add(
                        new Activity("Discover traditional Newari culture in Bhaktapur.",
                                "Bhaktapur", "Newari Cultural Learning"));

                afternoonActivitiesByPreference.get("culture").add(
                        new Activity("Explore the cultural heritage of Boudhanath.",
                                "Boudhanath Stupa", "Cultural Exploration"));

                afternoonActivitiesByPreference.get("culture").add(
                        new Activity("Visit the National Museum of Nepal.",
                                "National Museum of Nepal", "Museum Visit"));

                afternoonActivitiesByPreference.get("culture").add(
                        new Activity("Discover traditional arts and crafts in Patan.",
                                "Patan", "Traditional Arts Exploration"));

                eveningActivitiesByPreference.get("culture").add(new Activity(
                        "Enjoy traditional Nepali cuisine.",
                        "Kathmandu", "Cultural Exploration"
                ));

                eveningActivitiesByPreference.get("culture").add(new Activity(
                        "Explore the cultural atmosphere of Thamel.",
                        "Kathmandu", "Cultural Exploration"
                ));

                eveningActivitiesByPreference.get("culture").add(new Activity(
                        "Experience local music and cultural performances.",
                        "Kathmandu", "Cultural Exploration"
                ));

                eveningActivitiesByPreference.get("culture").add(new Activity(
                        "Explore the traditional streets of Patan.",
                        "Kathmandu", "Cultural Exploration"
                ));

                eveningActivitiesByPreference.get("culture").add(new Activity(
                        "Taste authentic Newari food.",
                        "Kathmandu", "Cultural Exploration"
                ));

                eveningActivitiesByPreference.get("culture").add(new Activity(
                        "Discover local handicrafts and traditional shops.",
                        "Kathmandu", "Cultural Exploration"
                ));
            }


            if (morningActivitiesByPreference.containsKey("sightseeing")) {

                morningActivitiesByPreference.get("sightseeing").add(
                        new Activity("Visit the iconic Swayambhunath Stupa.",
                                "Swayambhunath Stupa", "Sightseeing"));

                morningActivitiesByPreference.get("sightseeing").add(
                        new Activity("Explore Kathmandu Durbar Square.",
                                "Kathmandu Durbar Square", "Sightseeing"));

                morningActivitiesByPreference.get("sightseeing").add(
                        new Activity("Discover the beauty of Boudhanath Stupa.",
                                "Boudhanath Stupa", "Sightseeing"));

                morningActivitiesByPreference.get("sightseeing").add(
                        new Activity("Visit the sacred Pashupatinath Temple.",
                                "Pashupatinath Temple", "Sightseeing"));

                morningActivitiesByPreference.get("sightseeing").add(
                        new Activity("Enjoy panoramic views from Chandragiri Hills.",
                                "Chandragiri Hills", "Panoramic Viewing"));

                morningActivitiesByPreference.get("sightseeing").add(
                        new Activity("Explore the historic streets of Bhaktapur.",
                                "Bhaktapur", "Heritage Sightseeing"));

                afternoonActivitiesByPreference.get("sightseeing").add(
                        new Activity("Visit Patan Durbar Square.",
                                "Patan Durbar Square", "Heritage Sightseeing"));

                afternoonActivitiesByPreference.get("sightseeing").add(
                        new Activity("Explore the Garden of Dreams.",
                                "Garden of Dreams", "Garden Sightseeing"));

                afternoonActivitiesByPreference.get("sightseeing").add(
                        new Activity("Discover the attractions of Bhaktapur Durbar Square.",
                                "Bhaktapur Durbar Square", "Heritage Sightseeing"));

                afternoonActivitiesByPreference.get("sightseeing").add(
                        new Activity("Visit the National Museum of Nepal.",
                                "National Museum of Nepal", "Museum Sightseeing"));

                afternoonActivitiesByPreference.get("sightseeing").add(
                        new Activity("Explore the historic architecture of Kathmandu.",
                                "Kathmandu", "Architecture Sightseeing"));

                afternoonActivitiesByPreference.get("sightseeing").add(
                        new Activity("Enjoy the scenic views around Nagarkot.",
                                "Nagarkot", "Scenic Viewing"));

                eveningActivitiesByPreference.get("sightseeing").add(new Activity(
                        "Explore the lively streets of Thamel.",
                        "Kathmandu", "Sightseeing"
                ));

                eveningActivitiesByPreference.get("sightseeing").add(new Activity(
                        "Enjoy the evening atmosphere around Boudhanath.",
                        "Kathmandu", "Sightseeing"
                ));

                eveningActivitiesByPreference.get("sightseeing").add(new Activity(
                        "Take an evening walk around Kathmandu Durbar Square.",
                        "Kathmandu", "Sightseeing"
                ));

                eveningActivitiesByPreference.get("sightseeing").add(new Activity(
                        "Enjoy the city views from a nearby viewpoint.",
                        "Kathmandu", "Sightseeing"
                ));

                eveningActivitiesByPreference.get("sightseeing").add(new Activity(
                        "Explore the evening atmosphere of Patan.",
                        "Kathmandu", "Sightseeing"
                ));

                eveningActivitiesByPreference.get("sightseeing").add(new Activity(
                        "Enjoy a relaxing evening in the Kathmandu Valley.",
                        "Kathmandu", "Sightseeing"
                ));
            }

        }


        if (!destination.equals("pokhara") && !destination.equals("kathmandu")) {

            if (morningActivitiesByPreference.containsKey("adventure")) {
                morningActivitiesByPreference.get("adventure")
                        .add(new Activity(
                                "Enjoy hiking and adventure activities.",
                                destination,
                                "Adventure Activities"
                        ));

                afternoonActivitiesByPreference.get("adventure")
                        .add(new Activity(
                                "Try boating and other outdoor activities.",
                                destination,
                                "Outdoor Adventure"
                        ));

                eveningActivitiesByPreference.get("adventure").add(new Activity(
                        "Relax after an adventurous day.",
                        destination, "Relaxation"
                ));
            }

            if (morningActivitiesByPreference.containsKey("nature")) {
                morningActivitiesByPreference.get("nature")
                        .add(new Activity(
                                "Explore beautiful natural surroundings.",
                                destination,
                                "Nature Exploration"
                        ));

                afternoonActivitiesByPreference.get("nature")
                        .add(new Activity(
                                "Visit lakes, waterfalls and viewpoints.",
                                destination,
                                "Nature Sightseeing"
                        ));

                eveningActivitiesByPreference.get("nature").add(new Activity(
                        "Enjoy the peaceful natural atmosphere.",
                        destination, "Nature Exploration"
                ));
            }

            if (morningActivitiesByPreference.containsKey("culture")) {
                morningActivitiesByPreference.get("culture")
                        .add(new Activity(
                                "Visit temples and historical places.",
                                destination,
                                "Heritage Exploration"
                        ));

                afternoonActivitiesByPreference.get("culture")
                        .add(new Activity(
                                "Explore museums and local traditions.",
                                destination,
                                "Cultural Exploration"
                        ));

                eveningActivitiesByPreference.get("culture").add(new Activity(
                        "Experience local food and culture.",
                        destination, "Cultural Exploration"
                ));
            }
            if (morningActivitiesByPreference.containsKey("sightseeing")) {
                morningActivitiesByPreference.get("sightseeing")
                        .add(new Activity(
                                "Explore famous attractions and landmarks.",
                                destination,
                                "Landmark Sightseeing"
                        ));

                afternoonActivitiesByPreference.get("sightseeing")
                        .add(new Activity(
                                "Visit popular tourist destinations.",
                                destination,
                                "Tourist Sightseeing"
                        ));

                eveningActivitiesByPreference.get("sightseeing").add(new Activity(
                        "Enjoy an evening walk around the destination.",
                        destination, "Evening Sightseeing"
                ));
            }
        }
        // Separate selected preferences from fallback preferences

        List<String> selectedPreferences = new java.util.ArrayList<>();
        List<String> fallbackPreferences = new java.util.ArrayList<>();

        // Selected preferences
        if (hasNature) selectedPreferences.add("nature");
        if (hasSightseeing) selectedPreferences.add("sightseeing");
        if (hasCulture) selectedPreferences.add("culture");
        if (hasAdventure) selectedPreferences.add("adventure");

        // Fallback preferences in priority order
        if (!hasSightseeing) fallbackPreferences.add("sightseeing");
        if (!hasCulture) fallbackPreferences.add("culture");
        if (!hasNature) fallbackPreferences.add("nature");
        if (!hasAdventure) fallbackPreferences.add("adventure");

        // Determine activity distribution based on trip duration

        double selectedPreferenceRatio;

        if (totalDays <= 3) {
            selectedPreferenceRatio = 0.80;
        } else if (totalDays <= 7) {
            selectedPreferenceRatio = 0.70;
        } else if (totalDays <= 14) {
            selectedPreferenceRatio = 0.65;
        } else {
            selectedPreferenceRatio = 0.60;
        }

        // Calculate total available activity slots

        long totalActivitySlots = totalDays * 3;

        // Calculate selected and fallback activity targets

        int selectedActivityTarget = (int) Math.ceil(
                totalActivitySlots * selectedPreferenceRatio
        );

        int fallbackActivityTarget = (int) (
                totalActivitySlots - selectedActivityTarget
        );

        // Create separate activity pools for selected and fallback preferences

        Set<Activity> selectedMorningPool = new LinkedHashSet<>();
        Set<Activity> selectedAfternoonPool = new LinkedHashSet<>();
        Set<Activity> selectedEveningPool = new LinkedHashSet<>();

        Set<Activity> fallbackMorningPool = new LinkedHashSet<>();
        Set<Activity> fallbackAfternoonPool = new LinkedHashSet<>();
        Set<Activity> fallbackEveningPool = new LinkedHashSet<>();

        // Distribute selected activity targets across morning, afternoon, and evening

        int selectedBase = selectedActivityTarget / 3;
        int selectedRemainder = selectedActivityTarget % 3;

        int selectedMorningTarget = selectedBase + (selectedRemainder > 0 ? 1 : 0);
        int selectedAfternoonTarget = selectedBase + (selectedRemainder > 1 ? 1 : 0);
        int selectedEveningTarget = selectedBase;


        // Distribute fallback activities to fill the remaining daily slots

        int fallbackMorningTarget =
                Math.toIntExact(totalDays) - selectedMorningTarget;

        int fallbackAfternoonTarget =
                Math.toIntExact(totalDays) - selectedAfternoonTarget;

        int fallbackEveningTarget =
                Math.toIntExact(totalDays) - selectedEveningTarget;

        // Collect activities from selected preferences

        for (String preference : selectedPreferences) {

            selectedMorningPool.addAll(
                    morningActivitiesByPreference.get(preference)
            );

            selectedAfternoonPool.addAll(
                    afternoonActivitiesByPreference.get(preference)
            );

            selectedEveningPool.addAll(
                    eveningActivitiesByPreference.get(preference)
            );
        }

        // Collect activities from fallback preferences

        for (String preference : fallbackPreferences) {

            fallbackMorningPool.addAll(
                    morningActivitiesByPreference.get(preference)
            );

            fallbackAfternoonPool.addAll(
                    afternoonActivitiesByPreference.get(preference)
            );

            fallbackEveningPool.addAll(
                    eveningActivitiesByPreference.get(preference)
            );
        }

        System.out.println("===== ACTIVITY POOL SIZES =====");

        System.out.println("Selected Morning: " + selectedMorningPool.size());
        System.out.println("Fallback Morning: " + fallbackMorningPool.size());

        System.out.println("Selected Afternoon: " + selectedAfternoonPool.size());
        System.out.println("Fallback Afternoon: " + fallbackAfternoonPool.size());

        System.out.println("Selected Evening: " + selectedEveningPool.size());
        System.out.println("Fallback Evening: " + fallbackEveningPool.size());

        // Build weighted activity lists for each time slot

        List<Activity> morningList = buildWeightedActivityList(
                selectedMorningPool,
                fallbackMorningPool,
                selectedMorningTarget,
                fallbackMorningTarget
        );

        List<Activity> afternoonList = buildWeightedActivityList(
                selectedAfternoonPool,
                fallbackAfternoonPool,
                selectedAfternoonTarget,
                fallbackAfternoonTarget
        );

        List<Activity> eveningList = buildWeightedActivityList(
                selectedEveningPool,
                fallbackEveningPool,
                selectedEveningTarget,
                fallbackEveningTarget
        );

        // Provide fallback activities if a weighted list is empty

        if (morningList.isEmpty()) {
            morningList.add(new Activity(
                    "Explore popular attractions and landmarks.",
                    destination,
                    "General Sightseeing"
            ));
        }

        if (afternoonList.isEmpty()) {
            afternoonList.add(new Activity(
                    "Enjoy local activities and sightseeing.",
                    destination,
                    "General Activities"
            ));
        }

                if (eveningList.isEmpty()) {
                    eveningList.add(new Activity(
                            "Relax and enjoy local experiences.",
                            destination,
                            "Relaxation"
                    ));
                }

        StringBuilder itinerary = new StringBuilder();

        itinerary.append("========== TRAVEL ITINERARY ==========\n\n");

        itinerary.append("Starting Location: ")
                .append(request.startingLocation())
                .append("\n");

        itinerary.append("Destination: ")
                .append(request.destination())
                .append("\n");

        itinerary.append("Trip Duration: ")
                .append(totalDays)
                .append(" days\n\n");

        itinerary.append("Start Date: ")
                .append(request.startDate())
                .append("\n");

        itinerary.append("End Date: ")
                .append(request.endDate())
                .append("\n\n");

        itinerary.append("Total Budget: Rs. ")
                .append(request.budget())
                .append("\n");

        itinerary.append("Number of Travelers: ")
                .append(request.travelers())
                .append("\n\n");

        itinerary.append("Daily Budget Per Traveler: Rs. ")
                .append(String.format("%.2f", dailyBudgetPerTraveler))
                .append("\n\n");

        itinerary.append("Budget Category: ")
                .append(budgetCategory.toUpperCase())
                .append("\n\n");

        Map<String, java.math.BigDecimal> budgetBreakdown =
                budgetBreakdownCalculator.calculate(request);

        itinerary.append("========== ESTIMATED BUDGET BREAKDOWN ==========\n\n");

        budgetBreakdown.forEach((category, amount) ->
                itinerary.append(category)
                        .append(": Rs. ")
                        .append(amount)
                        .append("\n")
        );

        itinerary.append("\nNote: These are estimated budget allocations, not confirmed market prices.\n\n");

        String displayPreferences = request.preferences();

        if (displayPreferences == null || displayPreferences.isBlank()) {
            displayPreferences = "No specific preferences";
        }

        itinerary.append("Travel Preferences: ")
                .append(displayPreferences)
                .append("\n\n");

        itinerary.append("========== DAILY PLAN ==========\n\n");

        for (int day = 1; day <= totalDays; day++) {

            Activity morning = morningList.get((day - 1) % morningList.size());

            Activity afternoon = afternoonList.get((day - 1) % afternoonList.size());

            Activity evening = eveningList.get((day - 1) % eveningList.size());

            itinerary.append("Day ")
                    .append(day)
                    .append(" (")
                    .append(request.startDate().plusDays(day - 1))
                    .append("):\n\n");

            itinerary.append("Morning:\n")
                    .append(morning)
                    .append("\n\n");

            itinerary.append("Afternoon:\n")
                    .append(afternoon)
                    .append("\n\n");

            itinerary.append("Evening:\n")
                    .append(evening)
                    .append("\n\n");

            itinerary.append("Budget Suggestion:\n")
                    .append(budgetSuggestion)
                    .append("\n\n");
        }

        return itinerary.toString();

    }

    private <T> List<T> buildWeightedActivityList(
            Set<T> selectedPool,
            Set<T> fallbackPool,
            int selectedTarget,
            int fallbackTarget
    ) {
        List<T> result = new java.util.ArrayList<>();

        List<T> selectedList =
                new java.util.ArrayList<>(selectedPool);

        List<T> fallbackList =
                new java.util.ArrayList<>(fallbackPool);

        int totalSlots = selectedTarget + fallbackTarget;

        // Add unique selected activities first
        for (T activity : selectedList) {
            if (result.size() >= selectedTarget) {
                break;
            }

            if (!result.contains(activity)) {
                result.add(activity);
            }
        }

        // Repeat selected activities if needed to maintain weighting
        if (!selectedList.isEmpty()) {
            int index = 0;

            while (result.size() < selectedTarget) {
                result.add(selectedList.get(index % selectedList.size()));
                index++;
            }
        }

        // Add unique fallback activities
        for (T activity : fallbackList) {
            if (result.size() >= totalSlots) {
                break;
            }

            if (!result.contains(activity)) {
                result.add(activity);
            }
        }

        // Repeat fallback activities if needed
        if (!fallbackList.isEmpty()) {
            int index = 0;

            while (result.size() < totalSlots) {
                result.add(fallbackList.get(index % fallbackList.size()));
                index++;
            }
        }

        // Use selected activities if fallback activities are unavailable
        if (!selectedList.isEmpty()) {
            int index = 0;

            while (result.size() < totalSlots) {
                result.add(selectedList.get(index % selectedList.size()));
                index++;
            }
        }

        return result;
    }


}
