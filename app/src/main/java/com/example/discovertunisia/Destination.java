package com.example.discovertunisia;

/** One place in the local Tunisia destination catalogue. */
final class Destination {

    private final String id;
    private final String name;
    private final String governorate;
    private final String category;
    private final String description;
    private final int imageResource;
    private final double latitude;
    private final double longitude;
    private final String sourceUrl;

    Destination(String id, String name, String governorate, String category,
                String description, int imageResource, double latitude,
                double longitude, String sourceUrl) {
        this.id = id;
        this.name = name;
        this.governorate = governorate;
        this.category = category;
        this.description = description;
        this.imageResource = imageResource;
        this.latitude = latitude;
        this.longitude = longitude;
        this.sourceUrl = sourceUrl;
    }

    String getId() { return id; }
    String getName() { return name; }
    String getGovernorate() { return governorate; }
    String getCategory() { return category; }
    String getDescription() { return description; }
    int getImageResource() { return imageResource; }
    double getLatitude() { return latitude; }
    double getLongitude() { return longitude; }
    String getSourceUrl() { return sourceUrl; }
}
