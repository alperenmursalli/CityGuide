# EGE UNIVERSITY
## COMPUTER ENGINEERING DEPARTMENT
### MOBILE PROGRAMMING
### LOCATION-BASED CITY GUIDE (CITYGUIDE) PROJECT REPORT

**Group Members:**  
- Alperen Mürsallı (05220000313)  
- Özgür Say (05220000888)  

**Course Instructor:** Assoc. Prof. Özgün YILMAZ  
**Submission Date:** December 2026  

---

## TABLE OF CONTENTS

1. [PROJECT OVERVIEW & SYSTEM ARCHITECTURE](#1-project-overview--system-architecture)
2. [STRUCTURAL CLASSES & DATA LAYER](#2-structural-classes--data-layer)
   - 2.1. User.java
   - 2.2. Review.java
   - 2.3. Place.java
   - 2.4. MockRepository.java
   - 2.5. PlaceAdapter.java
   - 2.6. ReviewAdapter.java
3. [SPECIAL FEATURES & INTENT MECHANISMS](#3-special-features--intent-mechanisms)
   - 3.1. Implicit Intent for Directions (Google Maps)
   - 3.2. Implicit Intent for Data Sharing (ACTION_SEND)
   - 3.3. OpenStreetMap (osmdroid) & GPS Location
4. [HOW THE APPLICATION WORKS (SCREEN ARCHITECTURE)](#4-how-the-application-works-screen-architecture)
   - 4.1. Authentication Screen (AuthActivity.java)
   - 4.2. Explore Map Screen (ExploreMapActivity.java)
   - 4.3. Place Detail Screen (PlaceDetailActivity.java)
   - 4.4. Add Place Screen (AddPlaceActivity.java)
   - 4.5. Saved Places & Profile Screen (SavedPlacesActivity.java)
5. [CONCLUSION & EVALUATION](#5-conclusion--evaluation)

---

## 1. PROJECT OVERVIEW & SYSTEM ARCHITECTURE

This project is a location-based city guide Android application called CityGuide, created for the Mobile Programming course at Ege University, Computer Engineering Department, supervised by Assoc. Prof. Özgün YILMAZ.

The main goal of the app is to help users find nearby places and events (*cafes, study areas, concerts, exhibitions*) on an interactive map using their GPS location. Users can search, filter by categories, add new locations, and leave ratings and reviews.

### Technical Details & Technologies:
- **Language (Java):** Written in Java programming language.
- **SDK Versions:** Configured for Minimum SDK 24 (Android 7.0+) and Target SDK 37.
- **Map Library (osmdroid):** Open-source map library based on OpenStreetMap that runs without external API keys.
- **Location Services:** FusedLocationProviderClient and LocationNewOverlay are used for GPS location.
- **Data Storage (MockRepository):** In-memory ArrayList data repository following Singleton pattern for fast testing.
- **User Interface:** Material Design 3, CoordinatorLayout, ConstraintLayout, CardView, ChipGroup, and RecyclerView controls.

---

## 2. STRUCTURAL CLASSES & DATA LAYER

The app uses simple data classes and a repository to manage data and bind it to UI components.

### 2.1. User.java
User class stores user login details (username, email, password) for login, registration, and linking added places.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **User.java Code Snippet / Screenshot**  

```java
package com.example.cityguide.model;

// user model for authentication
public class User {
    private String id;
    private String username;
    private String email;
    private String password;

    public User(String id, String username, String email, String password) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
}
```

### 2.2. Review.java
Review class stores user feedback including rating, comment, reviewer username, and date. Displayed in RecyclerView.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **Review.java Code Snippet / Screenshot**  

```java
package com.example.cityguide.model;

// review model for user ratings and comments
public class Review {
    private String id;
    private String placeId;
    private String username;
    private float rating;
    private String comment;
    private String date;

    public Review(String id, String placeId, String username,
                  float rating, String comment, String date) {
        this.id = id;
        this.placeId = placeId;
        this.username = username;
        this.rating = rating;
        this.comment = comment;
        this.date = date;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public float getRating() { return rating; }
    public String getComment() { return comment; }
    public String getDate() { return date; }
}
```

### 2.3. Place.java
Place class represents a location or event. It contains place ID, title, category, coordinates (*latitude/longitude*), address, working hours, rating, image resource, description, favorite state, and review list.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **Place.java Code Snippet / Screenshot**  

```java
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
    public List<Review> getReviews() { return reviews; }
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
}
```

### 2.4. MockRepository.java
MockRepository class is a Singleton repository managing data in memory. It holds users, sample places, and reviews in ArrayLists.

addPlace() adds new places, addReview() adds reviews and recalculates average rating, and toggleFavorite() toggles favorite state.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **MockRepository.java Code Snippet / Screenshot**  

```java
package com.example.cityguide.data;

// mock data store for application
public class MockRepository {

    public static List<User> users = new ArrayList<>(Arrays.asList(
            new User("1", "alperen", "alperen@mail.com", "123456"),
            new User("2", "ozgur", "ozgur@mail.com", "123456")
    ));

    public static User currentUser = users.get(0);

    public static List<Place> places = new ArrayList<>(/* sample places */);

    // add new place to list
    public static void addPlace(Place place) { places.add(0, place); }

    // add new review and update average rating
    public static void addReview(String placeId, Review review) {
        for (Place place : places) {
            if (place.getId().equals(placeId)) {
                place.getReviews().add(review);
                double total = 0.0;
                for (Review r : place.getReviews()) { total += r.getRating(); }
                place.setRating((float) (total / place.getReviews().size()));
                break;
            }
        }
    }

    // toggle favorite state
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

### 2.5. PlaceAdapter.java
PlaceAdapter is a RecyclerView.Adapter for showing bookmarked and user-added places in SavedPlacesActivity.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **PlaceAdapter.java Code Snippet / Screenshot**  

### 2.6. ReviewAdapter.java
ReviewAdapter is a RecyclerView.Adapter for displaying user reviews on PlaceDetailActivity.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **ReviewAdapter.java Code Snippet / Screenshot**  

---

## 3. SPECIAL FEATURES & INTENT MECHANISMS

The app implements two implicit intents for external app integration.

### 3.1. Implicit Intent for Directions (Google Maps)
Clicking the "Get Directions" button creates a `geo:lat,lng` URI and starts an `Intent.ACTION_VIEW` for Google Maps. If Google Maps is not installed, it safely opens the location in a web browser.

### 3.2. Implicit Intent for Data Sharing (ACTION_SEND)
Clicking the "Share" button creates a text message with place details and rating using `Intent.ACTION_SEND`, allowing users to share via WhatsApp, Email, or SMS.

### 3.3. OpenStreetMap (osmdroid) & GPS Location
The app loads OpenStreetMap tiles using osmdroid. `MyLocationNewOverlay` and `GpsMyLocationProvider` show the user's location on the map.

---

## 4. HOW THE APPLICATION WORKS (SCREEN ARCHITECTURE)

The app has 5 main activity screens. Screenshots captured from the emulator are shown below.

### 4.1. Authentication Screen (AuthActivity.java)
Login and registration screen. Users sign in or create a new account, then move to ExploreMapActivity.

### 4.2. Explore Map Screen (ExploreMapActivity.java)
Main screen showing map centered at Ege University campus.
- **Category Chips:** Filter map markers by category (All, Cafe, Study Area, Concert, Exhibition).
- **Search Bar:** Search places live by typing in the search bar.
- **Summary Card:** Tap a marker pin to view place summary card at the bottom.
- **Action Buttons:** Floating button '+' opens AddPlaceActivity, and 'Favorites' opens SavedPlacesActivity.

### 4.3. Place Detail Screen (PlaceDetailActivity.java)
Shows place details, working hours, address, rating, and user reviews. Users can add/remove favorites, get directions, share, and post ratings.

### 4.4. Add Place Screen (AddPlaceActivity.java)
Form for adding new places. 'Use My Current Location' button fills location coordinates automatically.

### 4.5. Saved Places & Profile Screen (SavedPlacesActivity.java)
Lists favorited and user-created places using RecyclerView.

---

## 5. CONCLUSION & EVALUATION

The CityGuide application meets all project requirements. It is built in Java across 5 main activities, using osmdroid map, GPS location, RecyclerView adapters, and implicit intents.
