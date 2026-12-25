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
   - 3.3. OpenStreetMap (osmdroid) & GPS Location Integration
4. [HOW THE APPLICATION WORKS (SCREEN ARCHITECTURE)](#4-how-the-application-works-screen-architecture)
   - 4.1. Authentication Screen (AuthActivity.java)
   - 4.2. Explore Map Screen (ExploreMapActivity.java)
   - 4.3. Place Detail Screen (PlaceDetailActivity.java)
   - 4.4. Add Place Screen (AddPlaceActivity.java)
   - 4.5. Saved Places & Profile Screen (SavedPlacesActivity.java)
5. [CONCLUSION & EVALUATION](#5-conclusion--evaluation)

---

## 1. PROJECT OVERVIEW & SYSTEM ARCHITECTURE

This project is an Android application titled **Location-Based City Guide (CityGuide)**, developed in full compliance with the Mobile Programming course requirements at Ege University, Department of Computer Engineering, under the supervision of Assoc. Prof. Özgün YILMAZ.

The primary objective of the application is to allow users to interactively discover points of interest and events (*Cafes, Study Areas, Concerts, Exhibitions, etc.*) near their current real-time GPS location on a map, filter locations by category, search live via an instant search bar, register custom new locations, and engage socially by posting ratings and reviews.

### Technical Specifications & Used Technologies:
- **Programming Language (Java):** All application source code is written purely in the Java programming language.
- **SDK Versions:** Configured strictly according to Minimum SDK 24 (Android 7.0+) and Target / Compile SDK 37 standards.
- **Map Engine (osmdroid-android):** High-performance, open-source mapping engine based on OpenStreetMap, operating smoothly on device without requiring external API keys.
- **Location Services (play-services-location):** `MyLocationNewOverlay` and `GpsMyLocationProvider` are utilized to retrieve precise real-time GPS location coordinates.
- **Data Layer (MockRepository):** An in-memory `ArrayList` data repository adhering to the Singleton design pattern is built to enable fast, serverless testing.
- **User Interface (UI):** Material Design 3 components, `CoordinatorLayout`, `ConstraintLayout`, `CardView`, `ChipGroup`, and `RecyclerView` controls are incorporated.

---

## 2. STRUCTURAL CLASSES & DATA LAYER

Modular structural classes were designed to model, manage, and bind application data to user interface components.

### 2.1. User.java
The User class is the primary data model holding authentication information (username, email, password) for users in the system. It is required for user sign-in/sign-up procedures and linking added places/reviews to active user profiles.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **User.java Code Snippet / Screenshot**  
> *(Paste the source code screenshot or code snippet of User.java here)*

### 2.2. Review.java
The Review class models user feedback, containing a 1-5 star rating, comment text, reviewer username, and date. Reviews are displayed dynamically in place details using a `RecyclerView` adapter.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **Review.java Code Snippet / Screenshot**  
> *(Paste the source code screenshot or code snippet of Review.java here)*

### 2.3. Place.java
The Place class is the central structural model representing points of interest and events (*cafes, libraries, concert grounds, exhibition halls, etc.*) in the city guide. It encapsulates the place's unique ID, title, category, geographic coordinates (*latitude/longitude*), address, working hours, average rating, image resource, description, favorite status, creator username, and associated list of Review objects.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **Place.java Code Snippet / Screenshot**  
> *(Paste the source code screenshot or code snippet of Place.java here)*

### 2.4. MockRepository.java
The MockRepository class is a Singleton repository managing application-wide data. It persists all registered users (`User`), pre-configured sample locations (`Place`), and reviews (`Review`) inside in-memory ArrayList collections.

The `addPlace()` method prepends new user-added places to the dataset, while `addReview()` automatically computes and updates the place's overall rating upon receiving new reviews. The `toggleFavorite()` method flips the bookmark status of any given location.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **MockRepository.java Code Snippet / Screenshot**  
> *(Paste the source code screenshot or code snippet of MockRepository.java here)*

### 2.5. PlaceAdapter.java
The PlaceAdapter class is a custom `RecyclerView.Adapter` developed to render bookmarked and user-added places efficiently inside the `RecyclerView` widget on SavedPlacesActivity.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **PlaceAdapter.java Code Snippet / Screenshot**  
> *(Paste the source code screenshot or code snippet of PlaceAdapter.java here)*

### 2.6. ReviewAdapter.java
The ReviewAdapter class is a custom `RecyclerView.Adapter` that dynamically displays user feedback and star ratings on PlaceDetailActivity.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **ReviewAdapter.java Code Snippet / Screenshot**  
> *(Paste the source code screenshot or code snippet of ReviewAdapter.java here)*

---

## 3. SPECIAL FEATURES & INTENT MECHANISMS

To satisfy course requirements for external application data sharing and interoperability, two distinct Implicit Intent mechanisms were implemented.

### 3.1. Implicit Intent for Directions (Google Maps Integration)
Clicking the "Get Directions" button in `PlaceDetailActivity` prepares a `geo:latitude,longitude?q=place_title` URI and launches an `Intent.ACTION_VIEW` request. The intent explicitly targets package `com.google.android.apps.maps` to open Google Maps directly. If Google Maps is not installed on the host device, `ActivityNotFoundException` is caught safely, opening Google Maps in the web browser as a fallback.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **Get Directions Implicit Intent Code Snippet**  
> *(Paste the btnDirections.setOnClickListener code block screenshot here)*

### 3.2. Implicit Intent for Data Sharing (ACTION_SEND)
Clicking the "Share" button in `PlaceDetailActivity` constructs a formatted text payload containing the place title, address, description, and rating using `Intent.ACTION_SEND` with `text/plain` MIME type. `Intent.createChooser` prompts the system share dialog, allowing users to send location details via WhatsApp, Email, SMS, or other installed apps.

> 📷 **[ SCREENSHOT / SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **Social Sharing Implicit Intent Code Snippet**  
> *(Paste the btnShare.setOnClickListener code block screenshot here)*

### 3.3. OpenStreetMap (osmdroid) & GPS Location Integration
The app loads OpenStreetMap map tiles via the `osmdroid-android` library. Utilizing `MyLocationNewOverlay` and `GpsMyLocationProvider`, the user's real-time GPS location is depicted as an overlay icon on the map, automatically centering the map viewport.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **osmdroid & GPS Location Code Snippet**  
> *(Paste the ExploreMapActivity location permission and overlay setup code screenshot here)*

---

## 4. HOW THE APPLICATION WORKS (SCREEN ARCHITECTURE)

The application comprises 5 primary Activity screens engineered for an intuitive user workflow. Detailed descriptions of each screen are provided below.

### 4.1. Authentication Screen (AuthActivity.java)
The entry screen launched upon opening the application. Allows users to sign in with an existing username and password or register a new user account. On successful login, active user details are assigned to `MockRepository.currentUser`, navigating the user to the main map screen (`ExploreMapActivity`).

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **AuthActivity Screen Screenshot**  
> *(Paste the device screenshot of the AuthActivity screen here)*

### 4.2. Explore Map Screen (ExploreMapActivity.java)
The primary hub of the application. It launches centered at Ege University Campus / Izmir GPS coordinates, rendering nearby places as map marker pins categorized by type.

- **Category Filter Chips (ChipGroup):** Filter map markers in real time by clicking "All, Cafe, Study Area, Concert, Exhibition" chips.
- **Live Search Bar (EditText):** Live filtering performed via TextWatcher against place titles and descriptions as the user types.
- **Summary Card (CardView):** Tapping any marker pin displays a bottom CardView presenting title, category, rating, and address summary.
- **Quick Action Buttons:** The "+" Floating Action Button opens `AddPlaceActivity`, while the "Favorites" button opens `SavedPlacesActivity`.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **ExploreMapActivity Screen Screenshot**  
> *(Paste the device screenshot showing Map View, Chips, and Summary Card here)*

### 4.3. Place Detail Screen (PlaceDetailActivity.java)
Opened when clicking "View Details & Review" on the map summary card. Displays full address, working hours, detailed description, and calculated average rating.

Users can bookmark/unbookmark places with a single tap, request turn-by-turn directions, or share location details. The bottom section renders all user reviews inside a `RecyclerView`. Submitting a 1-5 star rating and comment recalculates the overall score and updates the list dynamically.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **PlaceDetailActivity Screen Screenshot**  
> *(Paste the device screenshot showing Place Details, Directions, Share Buttons, and Review List here)*

### 4.4. Add Place Screen (AddPlaceActivity.java)
A form activity enabling users to add custom cafes, study areas, or events to the map. Users enter place title, category, description, and address.

Clicking "Use My Current Location" automatically populates latitude, longitude, and address fields with GPS data. Tapping "Save Place" prepends the new location to `MockRepository`, making it visible immediately on the map.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **AddPlaceActivity Screen Screenshot**  
> *(Paste the device screenshot of the Add Place Form screen here)*

### 4.5. Saved Places & Profile Screen (SavedPlacesActivity.java)
A profile and saved places screen consolidating bookmarked locations and user-created places. Items are rendered inside a `RecyclerView` using `PlaceAdapter`. Clicking any place item opens its `PlaceDetailActivity`.

> 📷 **[ SCREENSHOT / CODE SNIPPET PLACEHOLDER ]**  
> **SavedPlacesActivity Screen Screenshot**  
> *(Paste the device screenshot of the Saved Places List screen here)*

---

## 5. CONCLUSION & EVALUATION

The Location-Based City Guide (CityGuide) Android application fully satisfies all course requirements set forth by Assoc. Prof. Özgün YILMAZ.

Built with a clean Java architecture across 5 core activities, the application seamlessly integrates osmdroid map engine, GPS location services, RecyclerView list managers, and two distinct Implicit Intent mechanisms.
