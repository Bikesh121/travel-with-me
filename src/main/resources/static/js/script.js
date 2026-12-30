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

    // Loading elements
    const loadingSection = document.getElementById("loadingSection");
    const loadingMessage = document.getElementById("loadingMessage");
    const travelResults = document.getElementById("travelResults");

    // Hide previous results
    travelResults.style.display = "none";

    // Show loading animation
    loadingSection.style.display = "block";

    // Scroll to loading animation
    loadingSection.scrollIntoView({
        behavior: "smooth",
        block: "center"
    });

    // Allow browser to render the loading animation
    await new Promise(resolve => {
        requestAnimationFrame(() => {
            requestAnimationFrame(resolve);
        });
    });

    // Disable button
    submitButton.disabled = true;
    submitButton.textContent = "Planning Your Adventure...";

    // Rotating loading messages
    const messages = [
        "Finding the best experiences for your trip...",
        "Planning your daily activities...",
        "Exploring exciting places to visit...",
        "Organizing your travel budget...",
        "Putting together your perfect adventure..."
    ];

    let messageIndex = 0;

    loadingMessage.textContent = messages[messageIndex];

    const messageInterval = setInterval(function () {

        messageIndex = (messageIndex + 1) % messages.length;

        loadingMessage.textContent = messages[messageIndex];

    }, 2500);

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

        renderItinerary(
            result.itinerary,
            result.travelDetails.destination
        );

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

        // Hide loading animation
        clearInterval(messageInterval);
        loadingSection.style.display = "none";

        // Show results section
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

        clearInterval(messageInterval);

        loadingSection.style.display = "none";

        submitButton.disabled = false;
        submitButton.textContent = "✨ Generate My Travel Plan";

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


// ==============================
// DOWNLOAD TRAVEL PLAN AS PDF
// ==============================

document.getElementById("downloadPdfButton").addEventListener("click", async function () {

    const results = document.getElementById("travelResults");
    const button = this;

    if (typeof html2pdf === "undefined") {
        alert("PDF library could not be loaded. Please check your internet connection.");
        return;
    }

    const originalText = button.textContent;

    button.disabled = true;
    button.textContent = "Preparing PDF...";
    button.style.display = "none";

    try {
        const options = {
            margin: 10,
            filename: "Travel-With-Me-Itinerary.pdf",

            image: {
                type: "jpeg",
                quality: 0.98
            },

            html2canvas: {
                scale: 1.5,
                useCORS: true,
                scrollX: 0,
                scrollY: 0,
                backgroundColor: "#ffffff",

                onclone: function (clonedDocument) {

                    const clonedResults =
                        clonedDocument.getElementById("travelResults");

                    clonedResults.style.display = "block";
                    clonedResults.style.width = "100%";
                    clonedResults.style.maxWidth = "100%";
                    clonedResults.style.margin = "0";
                    clonedResults.style.padding = "24px";
                    clonedResults.style.boxSizing = "border-box";
                    clonedResults.style.boxShadow = "none";
                    clonedResults.style.overflow = "visible";

                    const style = clonedDocument.createElement("style");

                    style.textContent = `
                        * {
                            animation: none !important;
                            transition: none !important;
                        }

                        html, body {
                            margin: 0 !important;
                            padding: 0 !important;
                        }

                        #travelResults {
                            width: 100% !important;
                            max-width: 100% !important;
                            margin: 0 !important;
                            padding: 24px !important;
                            box-shadow: none !important;
                        }

                        .trip-summary {
                            display: grid !important;
                            grid-template-columns: repeat(2, minmax(0, 1fr)) !important;
                            gap: 12px !important;
                        }

                        .budget-breakdown {
                            display: grid !important;
                            grid-template-columns: repeat(2, minmax(0, 1fr)) !important;
                            gap: 12px !important;
                        }

                        .summary-card,
                        .budget-item {
                            min-width: 0 !important;
                            break-inside: avoid !important;
                            page-break-inside: avoid !important;
                        }

                        .itinerary-day {
                            break-inside: avoid !important;
                            page-break-inside: avoid !important;
                            box-shadow: none !important;
                            transform: none !important;
                        }

                        .destination-photo {
                            break-inside: avoid !important;
                            page-break-inside: avoid !important;
                        }

                        .destination-photo img {
                            height: 240px !important;
                        }

                        .download-pdf-button {
                            display: none !important;
                        }
                    `;

                    clonedDocument.head.appendChild(style);
                }
            },

            jsPDF: {
                unit: "mm",
                format: "a4",
                orientation: "portrait"
            },

            pagebreak: {
                mode: ["css"],
                avoid: [
                    ".itinerary-day",
                    ".summary-card",
                    ".budget-item",
                    ".destination-photo"
                ]
            }
        };

        await html2pdf().set(options).from(results).save();

    } catch (error) {
        console.error("PDF generation failed:", error);
        alert("Unable to download the PDF. Please try again.");

    } finally {
        button.style.display = "";
        button.disabled = false;
        button.textContent = originalText;
    }
});

