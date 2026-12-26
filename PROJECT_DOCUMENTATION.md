# Location-Based City Guide Application - Project Documentation

## 1. About the Project
This application is a **Location-Based City Guide (City Guide)** mobile app developed in full compliance with the requirements of the Mobile Programming course at Ege University, Faculty of Engineering, Department of Computer Engineering. It allows users to view nearby locations, cafes, study areas, concerts, and exhibitions on a map, filter by category, add new locations, rate them, and leave reviews.

---

## 2. Technologies and Libraries Used
- **Programming Language:** Java
- **Minimum SDK:** 24 (Android 7.0+)
- **Target / Compile SDK:** 37
- **User Interface:** AppCompat theme, XML Layouts (ConstraintLayout, LinearLayout), hand-made shape drawables, RecyclerView.
- **Map Engine:** `osmdroid-android` (OpenStreetMap-based map view; tiles and geocoding from MapTiler, API key kept in `local.properties`).
- **Location Services:** `play-services-location`.
- **Data Layer:** Singleton `MockRepository` (`ArrayList`s with sample data, saved to SharedPreferences as JSON with org.json).

---

## 3. Screen Architecture and User Guide (5 Core Screens)

### 1. Authentication Screen (`AuthActivity`)
- **Function:** Allows users to log in or register a new account.
- **Features:** Username and password authentication, new account registration, error handling (`Toast` notifications).

### 2. Explore - Map View Screen (`ExploreMapActivity`)
- **Function:** The main landing screen. Centered around Ege University / Izmir GPS coordinates.
- **Features:**
  - Category filter chips (*All, Cafe, Study Area, Concert, Exhibition*).
  - Search bar for real-time location searches.
  - Colored pins (Markers) on the map and a summary card that opens upon clicking a pin.
  - Floating Action Button (`+` FAB) to add new locations and navigation to the saved places screen.

### 3. Place / Event Detail Screen (`PlaceDetailActivity`)
- **Function:** Displays full details of the selected location and enables social interaction.
- **Features:**
  - Place name, category, average rating, address, and working hours.
  - **Implicit Intent (Get Directions):** Triggers map navigation (`geo:lat,lng`).
  - **Implicit Intent (Share):** Shares location details via WhatsApp, email, etc., using `ACTION_SEND`.
  - Dynamic **RecyclerView** review list where users can rate (1-5 stars) and write comments.

### 4. Add New Place / Event Screen (`AddPlaceActivity`)
- **Function:** Allows users to add a new point or event to the map.
- **Features:** Input fields for title, category, description, address, and coordinates, plus a "Use My Current Location" quick-fill button.

### 5. Saved Places and Profile Screen (`SavedPlacesActivity`)
- **Function:** Lists and manages places bookmarked by the user or added to the system.

---

## 4. Security and Architectural Decisions
- **Local Data Storage:** Works without a server. Users, places, reviews and the login session are saved on the device with SharedPreferences as JSON text (`MockRepository`, `JsonConverter`), and sample users and places are added on the first start.
- **Implicit Intent Security:** Safe intent filters and package intent routing are used for data sharing with external applications.
- **Screen Rotation Compatibility:** Activity lifecycle management and state preservation are implemented.
