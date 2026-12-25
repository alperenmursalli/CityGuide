# 📍 CityGuide - Location-Based City Guide

Developed as part of the **Mobile Programming** course project at Ege University, Department of Computer Engineering.

CityGuide is an Android application built in **Java** that enables users to discover nearby places and events (Cafes, Study Areas, Concerts, Exhibitions), filter by categories, search in real time, add custom locations, and post ratings and reviews.

---

## 🚀 Key Features (5 Core Screens)

1. **🔑 Authentication Screen (`AuthActivity`)**
   - Username and password authentication.
   - New user account registration.

2. **🗺️ Explore Map Screen (`ExploreMapActivity`)**
   - Interactive OpenStreetMap view powered by `osmdroid`.
   - Category filtering chips (*All, Cafe, Study Area, Concert, Exhibition*).
   - Live search bar and map marker summary card.

3. **📍 Place Detail Screen (`PlaceDetailActivity`)**
   - Comprehensive place details, working hours, and average rating.
   - **Implicit Intent:** Navigation via Google Maps (`geo:lat,lng`).
   - **Implicit Intent:** Social sharing (`ACTION_SEND`).
   - 1-5 star rating system and dynamic RecyclerView review list.

4. **➕ Add Place Screen (`AddPlaceActivity`)**
   - Quick "Use My Current Location" auto-fill button.
   - Place name, category, description, address, and coordinate entry.

5. **⭐ Saved Places & Profile Screen (`SavedPlacesActivity`)**
   - Offline viewing of bookmarked and user-added places.

---

## 🛠️ Tech Stack & Architecture

- **Language:** Java
- **Min SDK:** 24 (Android 7.0+) | **Target SDK:** 37
- **Map Engine:** `osmdroid-android` (OpenStreetMap)
- **Location Services:** `play-services-location` (GPS)
- **UI Framework:** Material Design 3, XML Layouts, ConstraintLayout, CoordinatorLayout, RecyclerView
- **Data Layer:** Singleton `MockRepository` (In-memory dataset)

---

## 👥 Contributors

- **Alperen Mürsallı**
- **Özgür Say**
