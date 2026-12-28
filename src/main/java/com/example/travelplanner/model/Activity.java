
package com.example.travelplanner.model;

public class Activity {

    private String name;
    private String location;
    private String experience;

    public Activity(String name, String location, String experience) {
        this.name = name;
        this.location = location;
        this.experience = experience;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public String getExperience() {
        return experience;
    }


    public boolean isSameExperience(Activity other) {
        return this.location.equalsIgnoreCase(other.location)
                && this.experience.equalsIgnoreCase(other.experience);
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Activity other)) {
            return false;
        }

        return isSameExperience(other);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(
                location.toLowerCase(java.util.Locale.ROOT),
                experience.toLowerCase(java.util.Locale.ROOT)
        );
    }

    @Override
    public String toString() {
        return name;
    }

}

