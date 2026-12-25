package com.example.cityguide.model;

import java.util.ArrayList;
import java.util.List;

// place model for locations and events
public class Place {
    private String id;
    private String title;
    private String category;
    private double latitude;
    private double longitude;
    private String address;
    private String workingHours;
    private float rating;
    private int imageRes;
    private String imageUri;
    private String description;
    private List<Review> reviews;
    private boolean isFavorite;
    private String addedBy;

    public Place(String id, String title, String category, double latitude, double longitude,
                 String address, String workingHours, float rating, int imageRes, String description,
                 List<Review> reviews, boolean isFavorite, String addedBy) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
        this.workingHours = workingHours;
        this.rating = rating;
        this.imageRes = imageRes;
        this.description = description;
        this.reviews = (reviews != null) ? reviews : new ArrayList<>();
        this.isFavorite = isFavorite;
        this.addedBy = (addedBy != null) ? addedBy : "Admin";
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getAddress() { return address; }
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
    public String getWorkingHours() { return workingHours; }
    public String getDescription() { return description; }
    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
    public List<Review> getReviews() { return reviews; }
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
    public String getAddedBy() { return addedBy; }
}
