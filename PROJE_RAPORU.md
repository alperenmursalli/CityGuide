# EGE UNIVERSITY FACULTY OF ENGINEERING
## DEPARTMENT OF COMPUTER ENGINEERING
### MOBILE PROGRAMMING COURSE PROJECT REPORT

**Project Title:** Location-Based City Guide (CityGuide)  
**Group Members:**  
1. Alperen Mürsallı - [Student ID 1]  
2. Özgür Say - [Student ID 2]  

**Submission Date:** December 28, 2026  
**Course Instructor:** Assoc. Prof. Özgün YILMAZ  

---

## 1. Project Overview & Purpose

This project is an Android mobile application titled **Location-Based City Guide (CityGuide)**, developed in full compliance with the Mobile Programming course requirements at Ege University, Department of Computer Engineering.

The primary goal of the application is to enable users to view nearby points of interest and events (*Cafes, Study Areas, Concerts, Exhibitions, etc.*) on an interactive map centered at their current location, perform search and category filtering, add new custom places, and engage socially by submitting ratings and reviews.

---

## 2. System Specifications & Technical Architecture

The application incorporates modern Android development practices, tools, and libraries in **Java**:

- **Programming Language:** Java
- **SDK Requirements:** Minimum SDK 24 (Android 7.0+), Target / Compile SDK 37
- **User Interface Framework:** Material Design 3, XML Layouts, ConstraintLayout, CoordinatorLayout, CardView, ChipGroup, and RecyclerView.
- **Map Engine:** `osmdroid-android` (OpenStreetMap-based high-performance mapping library requiring no external API keys).
- **Location Services:** `play-services-location` (GPS-based location provider services).
- **Data Layer:** Singleton `MockRepository` (In-memory `ArrayList` data management for fast serverless testing).

---

## 3. Screen Architecture & User Workflow

The application seamlessly fulfills the 5 mandatory screen requirements:

### 3.1. Authentication Screen (`AuthActivity.java`)
Allows users to log in using a username and password or register a new account. Authentication is verified against `MockRepository` user records.

### 3.2. Explore Map Screen (`ExploreMapActivity.java`)
The main landing screen of the app. It centers on the user's real-time GPS location and renders nearby points of interest using map markers categorized by type. Features category filter chips and a live search bar at the top, along with a summary card at the bottom for selected markers.

### 3.3. Place Detail Screen (`PlaceDetailActivity.java`)
Opened upon clicking the map summary card. Displays working hours, address, average rating, "Get Directions" and "Share" buttons, as well as a dynamic list of user reviews.

### 3.4. Add Place Screen (`AddPlaceActivity.java`)
Opened via the `+` Floating Action Button on the map. Features a "Use My Current Location" quick-fill button, allowing users to enter place details, category, description, address, and coordinates.

### 3.5. Saved Places & Profile Screen (`SavedPlacesActivity.java`)
Lists bookmarked favorite places and user-added locations using a `RecyclerView` for offline viewing.

---

## 4. Implicit Intent Mechanisms & Custom Features

The application implements Implicit Intents for two key user interactions:

1. **Navigation Intent (Google Maps):** Triggered when clicking the `btnDirections` button using the `geo:lat,lng` URI scheme to launch Google Maps for turn-by-turn navigation, with a fallback to the web browser if Google Maps is unavailable.
2. **Social Sharing Intent:** Triggered when clicking the `btnShare` button using `Intent.ACTION_SEND` with `text/plain` MIME type to broadcast place details, address, and ratings to external apps (*WhatsApp, Email, etc.*).

---

## 5. Source Code & Annotations (Java)

### 5.1. Data Model ([Place.java](file:///home/alperen/AndroidStudioProjects/CityGuide2_Referans/app/src/main/java/com/example/cityguide/model/Place.java))
```java
package com.example.cityguide.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Data model representing points of interest and events in the city guide.
 */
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
    public String getWorkingHours() { return workingHours; }
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
    public List<Review> getReviews() { return reviews; }
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
    public String getAddedBy() { return addedBy; }
}
```

### 5.2. Mock Repository ([MockRepository.java](file:///home/alperen/AndroidStudioProjects/CityGuide2_Referans/app/src/main/java/com/example/cityguide/data/MockRepository.java))
```java
package com.example.cityguide.data;

import com.example.cityguide.model.Place;
import com.example.cityguide.model.Review;
import com.example.cityguide.model.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * In-memory repository handling data persistence and mock data in Java.
 */
public class MockRepository {

    public static List<User> users = new ArrayList<>(Arrays.asList(
            new User("1", "alperen", "alperen@mail.com", "123456"),
            new User("2", "ozgur", "ozgur@mail.com", "123456")
    ));

    public static User currentUser = users.get(0);

    public static List<Place> places = new ArrayList<>(/* Sample Places */);

    public static void addPlace(Place place) {
        places.add(0, place);
    }

    public static void addReview(String placeId, Review review) {
        for (Place place : places) {
            if (place.getId().equals(placeId)) {
                place.getReviews().add(review);
                double total = 0.0;
                for (Review r : place.getReviews()) {
                    total += r.getRating();
                }
                place.setRating((float) (total / place.getReviews().size()));
                break;
            }
        }
    }

    public static void toggleFavorite(String placeId) {
        for (Place place : places) {
            if (place.getId().equals(placeId)) {
                place.setFavorite(!place.isFavorite());
                break;
            }
        }
    }
}
```

### 5.3. Implicit Intent Implementation ([PlaceDetailActivity.java](file:///home/alperen/AndroidStudioProjects/CityGuide2_Referans/app/src/main/java/com/example/cityguide/ui/PlaceDetailActivity.java))
```java
// Implicit Intent: Get Directions (Google Maps Navigation)
btnDirections.setOnClickListener(v -> {
    Uri gmmIntentUri = Uri.parse("geo:" + place.getLatitude() + "," + place.getLongitude() + "?q=" + Uri.encode(place.getTitle()));
    Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
    mapIntent.setPackage("com.google.android.apps.maps");
    try {
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + place.getLatitude() + "," + place.getLongitude()));
            startActivity(browserIntent);
        }
    } catch (ActivityNotFoundException e) {
        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + place.getLatitude() + "," + place.getLongitude()));
        startActivity(browserIntent);
    }
});

// Implicit Intent: Social Sharing (ACTION_SEND)
btnShare.setOnClickListener(v -> {
    String shareText = "City Guide Recommendation:\n*" + place.getTitle() + "*\n" + place.getDescription() + "\nAddress: " + place.getAddress() + "\nRating: ⭐ " + place.getRating();
    Intent sendIntent = new Intent();
    sendIntent.setAction(Intent.ACTION_SEND);
    sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
    sendIntent.setType("text/plain");
    startActivity(Intent.createChooser(sendIntent, "Share Place"));
});
```

---

## 6. Application Screenshots

- **`AuthActivity`:** Login & Registration Screen  
- **`ExploreMapActivity`:** Map View, Category Chips & Summary Card  
- **`PlaceDetailActivity`:** Place Details, Directions & Share Buttons, Reviews List  
- **`AddPlaceActivity`:** Add New Place / Event Screen  
- **`SavedPlacesActivity`:** Saved & Bookmarked Places List  

---

## 7. Conclusion & Future Work

The Location-Based City Guide application successfully fulfills all course requirements by effectively integrating core Java Android components, osmdroid map engine, GPS location services, RecyclerView list adapters, and Implicit Intent mechanisms.
