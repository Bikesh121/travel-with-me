
async function checkBackend() {

    const result = document.getElementById("result");

    result.textContent = "Connecting...";

    try {

        const response = await fetch("/api/health");

        if (!response.ok) {
            throw new Error("Backend request failed");
        }

        const data = await response.text();

        result.textContent = data;

    } catch (error) {

        result.textContent = "Connection failed: " + error.message;

    }
}


function renderItinerary(itinerary, destination) {
    console.log("RENDER ITINERARY FUNCTION CALLED");

    const itineraryContent = document.getElementById("itineraryContent");

    // Clear previous itinerary
    itineraryContent.replaceChildren();

    // Separate individual days
    const dayMatches = [
        ...itinerary.matchAll(/Day\s+\d+\s+\([^)]+\):/g)
    ];

    const dayBlocks = dayMatches.map(function (match, index) {

        const start = match.index;

        const end = index + 1 < dayMatches.length
            ? dayMatches[index + 1].index
            : itinerary.length;

        return itinerary.substring(start, end);

    });

    // Fallback if the expected format is unavailable
    if (dayBlocks.length === 0) {
        itineraryContent.textContent = itinerary;
        return;
    }

    dayBlocks.forEach(function (dayBlock) {

        // Create daily card
        const dayCard = document.createElement("div");
        dayCard.className = "itinerary-day";

        // Extract day heading
        const headingMatch = dayBlock.match(
            /^Day\s+\d+\s+\([^)]+\):/
        );

        const dayHeading = document.createElement("h4");

        const dayTitle = document.createElement("span");
        dayTitle.textContent = headingMatch[0];

        const dayBadge = document.createElement("span");

        const dayNumberMatch = headingMatch[0].match(/Day\s+(\d+)/);

        const dayNumber = dayNumberMatch ? dayNumberMatch[1] : "";

        dayBadge.className = "day-badge";
        dayBadge.textContent = "DAY " + dayNumber;

        dayHeading.appendChild(dayTitle);
        dayHeading.appendChild(dayBadge);

        dayCard.appendChild(dayHeading);

        // Create two-column layout for photo and activities
        const dayBody = document.createElement("div");
        dayBody.className = "itinerary-day-body";

        dayCard.appendChild(dayBody);

        // Create daily activity photo container
        const photoContainer = document.createElement("div");
        photoContainer.className = "itinerary-photo";

        dayBody.appendChild(photoContainer);

        // Create container for daily activities
        const activityContainer = document.createElement("div");
        activityContainer.className = "itinerary-activities";

        dayBody.appendChild(activityContainer);

        // Extract actual activities from this day
        const activityParts = ["Morning", "Afternoon", "Evening"].map(
            function (sectionName) {
                const sectionRegex = new RegExp(
                    sectionName +
                    ":\\s*([\\s\\S]*?)(?=\\n\\s*(?:Morning|Afternoon|Evening|Budget Suggestion):|$)"
                );

                const match = dayBlock.match(sectionRegex);
                return match ? match[1].trim() : "";
            }
        ).filter(Boolean);

        const dayActivity = activityParts.join(" ").slice(0, 180);

        // Search using destination and actual activities
        loadItineraryPhoto(
            photoContainer,
            destination + " " + dayActivity,
            destination
        );

        // Extract individual sections
        const sections = [
            "Morning",
            "Afternoon",
            "Evening",
            "Budget Suggestion"
        ];

        sections.forEach(function (sectionName) {

            const sectionRegex = new RegExp(
                sectionName +
                ":\\s*([\\s\\S]*?)(?=\\n\\s*(?:Morning|Afternoon|Evening|Budget Suggestion):|$)"
            );

            const match = dayBlock.match(sectionRegex);

            if (match) {

                const sectionContainer = document.createElement("div");

                sectionContainer.className =
                    "itinerary-section " +
                    sectionName.toLowerCase().replace(" ", "-");

                const sectionHeading = document.createElement("h5");

                const sectionIcons = {
                    "Morning": "🌅",
                    "Afternoon": "☀️",
                    "Evening": "🌙",
                    "Budget Suggestion": "💰"
                };

                sectionHeading.textContent =
                    sectionIcons[sectionName] + " " + sectionName;

                const sectionText = document.createElement("p");
                sectionText.textContent = match[1].trim();

                sectionContainer.appendChild(sectionHeading);
                sectionContainer.appendChild(sectionText);

                if (sectionName === "Budget Suggestion") {
                    dayBody.appendChild(sectionContainer);
                } else {
                    activityContainer.appendChild(sectionContainer);
                }
            }

        });

        itineraryContent.appendChild(dayCard);

    });

}


// Automatically check backend when page loads
window.addEventListener("DOMContentLoaded", checkBackend);


// Handle travel form submission
document.getElementById("travelForm").addEventListener("submit", async function (event) {

    event.preventDefault();

    const form = event.target;

    const travelData = {
        startingLocation: form.startingLocation.value,
        destination: form.destination.value,
        startDate: form.startDate.value,
        endDate: form.endDate.value,
        budget: Number(form.budget.value),
        travelers: Number(form.travelers.value),
        preferences: form.preferences.value
    };

    const submitButton = form.querySelector("button[type='submit']");

    submitButton.disabled = true;
    submitButton.textContent = "Generating Your Plan...";

    try {

        const response = await fetch("/api/trips/plan", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(travelData)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error("Failed to create travel plan");
        }


        // Display trip summary
        const tripSummary = document.getElementById("tripSummary");

        tripSummary.replaceChildren();

        const tripDetails = result.travelDetails;

        const summaryItems = [
            {
                label: "Starting Location",
                value: tripDetails.startingLocation,
                icon: "📍"
            },
            {
                label: "Destination",
                value: tripDetails.destination,
                icon: "🗺️"
            },
            {
                label: "Departure Date",
                value: tripDetails.startDate,
                icon: "📅"
            },
            {
                label: "Return Date",
                value: tripDetails.endDate,
                icon: "📅"
            },
            {
                label: "Total Budget",
                value: "NPR " + Number(tripDetails.budget).toLocaleString(),
                icon: "💰"
            },
            {
                label: "Travelers",
                value: tripDetails.travelers + " People",
                icon: "👥"
            },
            {
                label: "Travel Preferences",
                value: tripDetails.preferences,
                icon: "✨"
            }
        ];

        summaryItems.forEach(function (item) {

            const card = document.createElement("div");
            card.className = "summary-card " +
                item.label.toLowerCase().replace(/\s+/g, "-");

            const icon = document.createElement("span");
            icon.className = "summary-icon";
            icon.textContent = item.icon;

            const label = document.createElement("span");
            label.className = "summary-label";
            label.textContent = item.label;

            const value = document.createElement("strong");
            value.className = "summary-value";
            value.textContent = item.value;

            card.appendChild(icon);
            card.appendChild(label);
            card.appendChild(value);

            tripSummary.appendChild(card);

        });

        // Display structured daily itinerary
        console.log("ABOUT TO RENDER ITINERARY");
        renderItinerary(result.itinerary, result.travelDetails.destination);
        loadDestinationPhoto(result.travelDetails.destination);

        // Extract and display budget breakdown
        const budgetBreakdown = document.getElementById("budgetBreakdown");

        budgetBreakdown.replaceChildren();

        const budgetHeader = "========== ESTIMATED BUDGET BREAKDOWN ==========";
        const preferencesHeader = "Travel Preferences:";

        const budgetStart = result.itinerary.indexOf(budgetHeader);
        const budgetEnd = result.itinerary.indexOf(
            preferencesHeader,
            budgetStart
        );

        if (budgetStart !== -1 && budgetEnd !== -1) {

            const budgetSection = result.itinerary.substring(
                budgetStart + budgetHeader.length,
                budgetEnd
            );

            const budgetLines = budgetSection.match(
                /^[A-Za-z &]+:\s*Rs\.\s*[\d,.]+/gm
            );

            if (budgetLines) {

                budgetLines.forEach(function (line) {

                    const parts = line.split(":");

                    const category = parts[0].trim();
                    const amount = parts.slice(1).join(":").trim();

                    const budgetItem = document.createElement("div");

                    budgetItem.className = "budget-item";

                    const categoryElement = document.createElement("span");
                    categoryElement.textContent = category;

                    const amountElement = document.createElement("strong");
                    amountElement.textContent = amount;

                    budgetItem.appendChild(categoryElement);
                    budgetItem.appendChild(amountElement);

                    budgetBreakdown.appendChild(budgetItem);

                });

            } else {

                budgetBreakdown.textContent =
                    "Budget breakdown could not be extracted.";

            }

        } else {

            budgetBreakdown.textContent =
                "Budget breakdown is not available.";

        }

        // Show results section
        const travelResults = document.getElementById("travelResults");

        travelResults.style.display = "block";

        // Scroll to results
        travelResults.scrollIntoView({
            behavior: "smooth"
        });

        console.log("Travel Details:", result.travelDetails);
        console.log("Generated By:", result.generatedBy);

    } catch (error) {

        alert("Error: " + error.message);

        console.error(error);

    } finally {

        submitButton.disabled = false;
        submitButton.textContent = "Generate Travel Plan";

    }

});

async function loadDestinationPhoto(destination) {
    const photoContainer = document.getElementById("destinationPhoto");

    photoContainer.style.display = "none";
    photoContainer.innerHTML = "";

    try {
        const response = await fetch(
            `/api/photos/search?query=${encodeURIComponent(destination)}`
        );

        if (!response.ok) {
            throw new Error("Failed to fetch destination photo");
        }

        const data = await response.json();

        if (!data.results || data.results.length === 0) {
            return;
        }

        const photo = data.results[0];

        const image = document.createElement("img");
        image.src = photo.urls.regular;
        image.alt = photo.alt_description || destination;

        photoContainer.appendChild(image);

        // Add dark gradient overlay
        const overlay = document.createElement("div");
        overlay.className = "destination-overlay";

        // Destination title
        const title = document.createElement("h2");
        title.textContent = destination;

        // Tagline
        const tagline = document.createElement("p");
        tagline.textContent = "Discover your next unforgettable adventure";

        // Add text to overlay
        overlay.appendChild(title);
        overlay.appendChild(tagline);

        // Add overlay to photo container
        photoContainer.appendChild(overlay);
        photoContainer.style.display = "block";

    } catch (error) {
        console.error("Destination photo error:", error);
    }
}

async function loadItineraryPhoto(photoContainer, searchQuery, fallbackQuery) {

    try {
        let response = await fetch(
            `/api/photos/search?query=${encodeURIComponent(searchQuery)}`
        );

        if (!response.ok) {
            throw new Error("Failed to fetch itinerary photo");
        }

        let data = await response.json();

        console.log("Primary photo results:", data);

        // If no activity photos are found, search the destination
        if (!data.results || data.results.length === 0) {

            console.log("Trying fallback search:", fallbackQuery);

            response = await fetch(
                `/api/photos/search?query=${encodeURIComponent(fallbackQuery)}`
            );

            if (!response.ok) {
                throw new Error("Fallback photo search failed");
            }

            data = await response.json();
        }

        if (!data.results || data.results.length === 0) {
            console.log("No photos found.");
            return;
        }

        const photo = data.results[0];

        const image = document.createElement("img");
        image.src = photo.urls.regular;
        image.alt = photo.alt_description || fallbackQuery;
        image.loading = "lazy";

        photoContainer.appendChild(image);

    } catch (error) {
        console.error("Itinerary photo error:", error);
    }
}
