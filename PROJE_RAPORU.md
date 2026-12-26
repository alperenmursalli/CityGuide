# EGE UNIVERSITY
## COMPUTER ENGINEERING DEPARTMENT
### MOBILE PROGRAMMING
### LOCATION-BASED CITY GUIDE (CityGuide)

**Alperen Mürsallı - Özgür Say**  
05220000313 - 05220000888  
Course Instructor: Assoc. Prof. Özgün Yılmaz  
Mobile Programming 2026-2027  
December 2026  

---

## TABLE OF CONTENTS

1. PROJECT OVERVIEW & SYSTEM ARCHITECTURE
   - Technical Details and Technologies
2. STRUCTURAL CLASSES & DATA LAYER
   - 2.1. User.java
   - 2.2. Review.java
   - 2.3. Place.java
   - 2.4. MockRepository.java
   - 2.5. PlaceAdapter.java
   - 2.6. ReviewAdapter.java
3. SPECIAL FEATURES & INTENT MECHANISMS
   - 3.1. Directions with Google Maps (Implicit Intent)
   - 3.2. Sharing a Place (ACTION_SEND Implicit Intent)
   - 3.3. Map Tiles (osmdroid and MapTiler)
   - 3.4. GPS Location
   - 3.5. Address Search (Geocoding)
   - 3.6. Category Pins
   - 3.7. Photo Upload
   - 3.8. Data Persistence and Session
4. HOW THE APPLICATION WORKS (SCREEN ARCHITECTURE)
   - 4.1. Authentication Screen (AuthActivity.java)
   - 4.2. Explore Map Screen (ExploreMapActivity.java)
   - 4.3. Place Detail Screen (PlaceDetailActivity.java)
   - 4.4. Add Place Screen (AddPlaceActivity.java)
   - 4.5. Saved Places Screen (SavedPlacesActivity.java)
5. EXTRA FEATURES (BEYOND THE REQUIREMENTS)
   - 5.1. Distance to Each Place
   - 5.2. Search Any Address on the Map
   - 5.3. Automatic Address from the Location
   - 5.4. Managing Your Own Places (Delete)
   - 5.5. Data Kept After the App Is Closed
   - 5.6. Directions Also Without Google Maps
   - 5.7. Photos That Do Not Get Lost
   - 5.8. Live Rating and Review Date
   - 5.9. Screens Made for New Android Versions
6. CONCLUSION & EVALUATION

---

## 1. PROJECT OVERVIEW & SYSTEM ARCHITECTURE

This project is a location-based city guide Android application called CityGuide. It was developed for the Mobile Programming course. The app shows nearby places and events on a map and lets users read and write reviews.

The main goal of the app is to help users find places and events around them such as cafes, study areas, concerts and exhibitions. Users can filter places by category, search for an address, see place details, add their own places with a photo, save favorites and leave star ratings with comments.

### Technical Details and Technologies

**Technologies covered in the course**

- **Language and SDK:** The whole app is written in Java with the classic View system, Kotlin is not used. Minimum SDK is 24 (Android 7.0) and Target SDK is 37.  
  ***In the course:*** *Covered. The course was given with Java.*
- **Activities and Intents:** The app has five activities. They open each other with explicit intents and send data with extras (PLACE_ID, EXTRA_LAT, EXTRA_LNG). Get Directions (ACTION_VIEW with a geo: URI) and Share (ACTION_SEND) are implicit intents.  
  ***In the course:*** *Covered (explicit and implicit intents, intent extras).*
- **User Interface:** The theme is Theme.AppCompat.Light.NoActionBar with colorPrimary, colorPrimaryDark and colorAccent. The screens are built with ConstraintLayout, LinearLayout and ScrollView. The cards, the category filters and the round buttons are normal LinearLayout, TextView and ImageButton views. Their look comes from our own XML shape drawables (rounded corners, border) and android:elevation gives the shadow.  
  ***In the course:*** *Covered. Material Design 3, CoordinatorLayout, CardView and ChipGroup were not shown in class, so we did not use them and made the same look with the basic views.*
- **RecyclerView:** PlaceAdapter and ReviewAdapter are written by hand with Adapter, ViewHolder and LinearLayoutManager. The adapter is created once and then refreshed with notifyDataSetChanged() or notifyItemInserted(), like updateUI() in the book.  
  ***In the course:*** *Covered.*
- **Data Storage (SharedPreferences):** MockRepository saves the users, places, reviews, favorites and the login session to SharedPreferences, so nothing is lost when the app is closed.  
  ***In the course:*** *Covered. If we are asked why not SQLite: our data is small and always read all together, so keeping one JSON text for each list was simpler. If the data gets bigger or needs searching, SQLite would be the next step.*
- **JSON (org.json):** JsonConverter turns the lists into JSON text with JSONObject and JSONArray before saving, and reads them back when the app starts. The answer of the geocoding service is read the same way.  
  ***In the course:*** *Covered. JSONObject and JSONArray are already part of Android, so no extra library is needed.*
- **Network and Background Work:** The geocoding request is sent with HttpURLConnection on a background thread (ExecutorService). A Handler on the main Looper sends the result back to the UI thread.  
  ***In the course:*** *HttpURLConnection, Handler and Looper were covered. AsyncTask was covered too, but it is deprecated since Android 11, so we used a background thread with a Handler. It does the same job as doInBackground and onPostExecute.*

**Technologies not covered in the course (needed for the project)**

- **Map (osmdroid and MapTiler):** The map is drawn with osmdroid, an open source OpenStreetMap library. The map tiles come from MapTiler. The MapTiler key is kept in local.properties and read through BuildConfig, so it is not written in the code or uploaded to git.  
  ***Why we used it:*** *A map is the main requirement of a location based city guide. We chose osmdroid instead of Google Maps because it is open source, it does not need a Google billing account, and it is added to the XML layout like a normal view.*
- **Location (FusedLocationProviderClient):** The device location is read with FusedLocationProviderClient for the "Use My Current Location" button, the distance on the summary card and the sorting of saved places. MyLocationNewOverlay shows the blue dot on the map.  
  ***Why we used it:*** *Nearby places can not work without the user position. FusedLocationProviderClient is the location API that Google recommends. It chooses GPS, Wi-Fi or mobile network by itself and uses less battery than the old LocationManager.*
- **Runtime Permission:** ACCESS_FINE_LOCATION is asked while the app runs with ActivityCompat.requestPermissions(), and the answer comes to onRequestPermissionsResult().  
  ***Why we used it:*** *Since Android 6.0 location is a dangerous permission. The app must ask the user at runtime, otherwise the location calls throw a SecurityException.*
- **Geocoding:** The search button turns a typed text into coordinates with the MapTiler geocoding API. A long press on the map or the current location is turned into an address with the Android Geocoder class.  
  ***Why we used it:*** *Users think in addresses but the map works with coordinates, so a city guide needs this. In the code it is only an HTTP request that we read with org.json, both of which we saw in class.*
- **Photo Picker (ActivityResultContracts.GetContent):** The user picks a photo from the gallery. The photo is copied into the app folder so it is still there later.  
  ***In the course:*** *startActivityForResult was covered. This is its new version (the old method is deprecated) and it works the same way: we open another app and get the result back in a callback.*
- **Package Visibility (<queries>):** Google Maps is listed with <queries> in AndroidManifest.xml.  
  ***Why we used it:*** *Since Android 11 an app can not see the other installed apps unless it lists them. Without it the Get Directions button would always open the browser.*
---

## 2. STRUCTURAL CLASSES & DATA LAYER

The app uses small data classes and one repository class to keep the data and bind it to the user interface with adapters.

### 2.1. User.java

User class stores the login details (id, username, email, password). It is used for login and registration.

```java
package com.example.cityguide.model;

// user class, keeps the login info of one account
public class User {
    private String id;
    private String username;
    private String email;
    // plain text, its only a course project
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

Review class stores one review: the rating, the comment, the reviewer username and the date. Reviews are shown on the place detail screen.

```java
package com.example.cityguide.model;

// one review of a place, a rating from 1 to 5 and a comment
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
    public String getPlaceId() { return placeId; }
    public String getUsername() { return username; }
    public float getRating() { return rating; }
    public String getComment() { return comment; }
    public String getDate() { return date; }
}
```

### 2.3. Place.java

Place class represents a place or event. It holds the id, title, category, coordinates, address, working hours, rating, description, review list, favorite flag and an optional photo path (imageUri) for user photos.

```java
package com.example.cityguide.model;

// one place or event on the map
public class Place {
    private String id;
    private String title;
    // Cafe, Study Area, Concert or Exhibition, filters and pin colors use this
    private String category;
    private double latitude;
    private double longitude;
    private String address;
    private String workingHours;
    private float rating;
    private int imageRes;
    // path of the picked photo, null if there is none
    private String imageUri;
    private String description;
    private List<Review> reviews;
    private boolean isFavorite;
    // Admin for the sample places, otherwise the username
    private String addedBy;

    public Place(String id, String title, String category, double latitude, double longitude,
                 String address, String workingHours, float rating, int imageRes,
                         String description,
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
        // list should not be null or add() crashes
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
    public String getWorkingHours() { return workingHours; }
    public String getDescription() { return description; }
    public int getImageRes() { return imageRes; }
    public String getImageUri() { return imageUri; }
    public List<Review> getReviews() { return reviews; }
    public boolean isFavorite() { return isFavorite; }
    public String getAddedBy() { return addedBy; }

    public void setRating(float rating) { this.rating = rating; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
}
```

### 2.4. MockRepository.java

MockRepository keeps the users and places in ArrayLists. All its fields are static, so every screen uses the same lists. After every change the data is saved to SharedPreferences. SharedPreferences can only keep simple values like Strings, so the lists are first turned into JSON text by JsonConverter, which uses org.json (JSONObject and JSONArray). When the app starts, CityGuideApp calls load() and the JSON is turned back into objects. On the first start nothing is saved yet, so the sample data is saved. The id of the logged-in user is saved too, so the user stays logged in until Log Out. addPlace(), addReview(), toggleFavorite() and deletePlace() change the data and then call save(). addReview() also calculates the new average rating of the place. isMine() tells if a place was added by the logged-in user, so only those places can be deleted.

```java
package com.example.cityguide.data;

// keeps all the data of the app, everything is static so every screen uses the same lists
// after every change the lists are saved to shared preferences as json text
public class MockRepository {

    private static final String PREFS = "cityguide_store";
    private static final String KEY_PLACES = "places_json";
    private static final String KEY_USERS = "users_json";
    private static final String KEY_CURRENT_USER = "current_user_id";
    // who is logged in, removed on logout
    private static final String KEY_LOGGED_IN = "logged_in_user_id";

    private static SharedPreferences prefs;

    public static List<User> users = new ArrayList<>(defaultUsers());
    public static List<Place> places = new ArrayList<>(defaultPlaces());
    public static User currentUser = users.get(0);

    // called once from CityGuideApp
    // first time there is nothing saved so we save the sample data
    public static void load(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        String placesJson = prefs.getString(KEY_PLACES, null);
        String usersJson = prefs.getString(KEY_USERS, null);

        if (placesJson == null || usersJson == null) {
            save();
            return;
        }

        try {
            // json text back to objects
            List<Place> savedPlaces = JsonConverter.placesFromJson(placesJson);
            List<User> savedUsers = JsonConverter.usersFromJson(usersJson);
            places = savedPlaces;
            if (!savedUsers.isEmpty()) {
                users = savedUsers;
            }
        } catch (JSONException e) {
            // data is broken, keep the sample data
            save();
        }

        String currentId = prefs.getString(KEY_CURRENT_USER, null);
        currentUser = findUserById(currentId);
        if (currentUser == null) {
            currentUser = users.get(0);
        }
    }

    // lists to json text and save them, apply() writes in the background
    public static void save() {
        if (prefs == null) {
            return;
        }
        try {
            prefs.edit()
                    .putString(KEY_PLACES, JsonConverter.placesToJson(places))
                    .putString(KEY_USERS, JsonConverter.usersToJson(users))
                    .putString(KEY_CURRENT_USER,
                            currentUser != null ? currentUser.getId() : null)
                    .apply();
        } catch (JSONException e) {
        }
    }

    public static void addReview(String placeId, Review review) {
        for (Place place : places) {
            if (place.getId().equals(placeId)) {
                place.getReviews().add(review);
                double total = 0.0;
                for (Review r : place.getReviews()) {
                    total += r.getRating();
                }
                // new average of all reviews
                place.setRating((float) (total / place.getReviews().size()));
                break;
            }
        }
        save();
    }
}
```

JsonConverter.java does this conversion by hand. Every field of a place is written with its own key, and the reviews are kept inside the place as a second JSON array. When reading, getString() and getDouble() are used for keys that must be there, and optString() or optBoolean() for keys that can be missing, so a missing value does not crash the app.

```java
package com.example.cityguide.data;

// turns our objects into json text and back with org.json (JSONObject, JSONArray)
// shared preferences can only keep simple values like strings so we need this
public class JsonConverter {

    private static JSONObject placeToJson(Place place) throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", place.getId());
        obj.put("title", place.getTitle());
        obj.put("category", place.getCategory());
        obj.put("latitude", place.getLatitude());
        obj.put("longitude", place.getLongitude());
        obj.put("address", place.getAddress());
        obj.put("workingHours", place.getWorkingHours());
        obj.put("rating", (double) place.getRating());
        obj.put("imageRes", place.getImageRes());
        // if it is null put() just skips the key
        obj.put("imageUri", place.getImageUri());
        obj.put("description", place.getDescription());
        obj.put("isFavorite", place.isFavorite());
        obj.put("addedBy", place.getAddedBy());

        // reviews go inside the place as another json array
        JSONArray reviews = new JSONArray();
        for (Review review : place.getReviews()) {
            reviews.put(reviewToJson(review));
        }
        obj.put("reviews", reviews);
        return obj;
    }

    // getString for keys that must be there, optString for keys that can be missing
    private static Place placeFromJson(JSONObject obj) throws JSONException {
        List<Review> reviews = new ArrayList<>();
        JSONArray reviewArray = obj.optJSONArray("reviews");
        if (reviewArray != null) {
            for (int i = 0; i < reviewArray.length(); i++) {
                reviews.add(reviewFromJson(reviewArray.getJSONObject(i)));
            }
        }

        Place place = new Place(
                obj.getString("id"),
                obj.getString("title"),
                obj.optString("category", "Cafe"),
                obj.getDouble("latitude"),
                obj.getDouble("longitude"),
                obj.optString("address", ""),
                obj.optString("workingHours", ""),
                (float) obj.optDouble("rating", 0.0),
                obj.optInt("imageRes", android.R.drawable.ic_menu_gallery),
                obj.optString("description", ""),
                reviews,
                obj.optBoolean("isFavorite", false),
                obj.optString("addedBy", "Admin")
        );
        if (obj.has("imageUri") && !obj.isNull("imageUri")) {
            place.setImageUri(obj.getString("imageUri"));
        }
        return place;
    }
}
```

### 2.5. PlaceAdapter.java

PlaceAdapter is a RecyclerView adapter written by hand with a ViewHolder. It shows the favorite places and the places the user added in a list on the Saved Places screen. It has two listeners: a click opens the detail screen and a long press is used for deleting. Places of the logged-in user get an "Added by you" label. The adapter is created only once. When the screen opens again it gets the new list with setPlaces(), and notifyDataSetChanged() draws the rows again, like updateUI() in the book.

```java
package com.example.cityguide.adapter;

// recyclerview adapter for the saved places list, one row is item_place.xml
public class PlaceAdapter extends RecyclerView.Adapter<PlaceAdapter.ViewHolder> {

    public interface OnPlaceClickListener {
        void onPlaceClick(Place place);
    }

    // long press, the saved screen uses it for deleting
    public interface OnPlaceLongClickListener {
        void onPlaceLongClick(Place place);
    }

    private List<Place> places;
    private final OnPlaceClickListener listener;
    private final OnPlaceLongClickListener longListener;

    public PlaceAdapter(List<Place> places, OnPlaceClickListener listener,
            OnPlaceLongClickListener longListener) {
        this.places = places;
        this.listener = listener;
        this.longListener = longListener;
    }

    // activity gives the new list and then calls notifyDataSetChanged()
    public void setPlaces(List<Place> places) {
        this.places = places;
    }

    // keeps the views of one row so findViewById runs only once
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvCategoryRating;
        TextView tvAddress;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategoryRating = itemView.findViewById(R.id.tvCategoryRating);
            tvAddress = itemView.findViewById(R.id.tvAddress);
        }
    }

    // new row from item_place.xml
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_place,
                parent, false);
        return new ViewHolder(view);
    }

    // fill the row with the place at this position
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Place place = places.get(position);
        holder.tvTitle.setText(place.getTitle());
        // Locale.US so the number has a dot not a comma
        String info = String.format(Locale.US, "%s • ⭐ %.1f", place.getCategory(),
                place.getRating());
        // so the user sees which ones can be deleted
        if (MockRepository.isMine(place)) {
            info += " • " + holder.itemView.getContext().getString(R.string.added_by_you);
        }
        holder.tvCategoryRating.setText(info);
        holder.tvAddress.setText(place.getAddress());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPlaceClick(place);
            }
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (longListener != null) {
                longListener.onPlaceLongClick(place);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return places.size();
    }
}
```

### 2.6. ReviewAdapter.java

ReviewAdapter is a RecyclerView adapter. It shows the reviews under a place on the detail screen. It uses the same list object as the place, so when a new review is added, notifyItemInserted() only adds the new row at the end.

```java
package com.example.cityguide.adapter;

// adapter for the reviews on the detail screen, one row is item_review.xml
// it uses the same list as the place so a new review only needs notifyItemInserted()
public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ViewHolder> {

    private final List<Review> reviews;

    public ReviewAdapter(List<Review> reviews) {
        this.reviews = reviews;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvReviewHeader;
        TextView tvComment;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvReviewHeader = itemView.findViewById(R.id.tvReviewHeader);
            tvComment = itemView.findViewById(R.id.tvComment);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review,
                parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Review review = reviews.get(position);
        holder.tvReviewHeader.setText(String.format(Locale.US, "%s • ⭐ %.1f (%s)",
                review.getUsername(), review.getRating(), review.getDate()));
        holder.tvComment.setText(review.getComment());
    }

    @Override
    public int getItemCount() {
        return reviews.size();
    }
}
```

---

## 3. SPECIAL FEATURES & INTENT MECHANISMS

This section explains the special features of CityGuide one by one: what the user sees, how it works inside the app, and which classes, methods and Android parts do the work. The related code is shown under each part.

### 3.1. Directions with Google Maps (Implicit Intent)

The Get Directions button is on two screens: on the summary card of the map screen and on the place detail screen. Our app does not draw a route itself. It gives this job to Google Maps with an implicit intent, because Google Maps already knows the roads, the traffic and has turn by turn navigation.

**How it works:** The app builds a URI like geo:38.4556,27.2281?q=Campus%20Cafe from the latitude, longitude and name of the place. An Intent with ACTION_VIEW and this URI is created, and setPackage("com.google.android.apps.maps") asks for the Google Maps app. resolveActivity() checks if Google Maps is installed. If it is, startActivity() opens Google Maps with a pin on the place. If it is not installed, a second intent opens https://www.google.com/maps/search/?api=1&query=lat,lng in the browser, so the button always works.

**Package visibility:** Since Android 11 an app can only see other installed apps if it lists them in the manifest. That is why AndroidManifest.xml has a <queries> block with the Google Maps package. Without it resolveActivity() would always return null.

```java
// implicit intent with a geo: uri, google maps app or the browser if it is not installed
// resolveActivity works on android 11+ because of <queries> in the manifest
btnDirections.setOnClickListener(v -> {
    Uri gmmIntentUri = Uri.parse("geo:" + place.getLatitude() + "," + place.getLongitude()
            + "?q=" + Uri.encode(place.getTitle()));
    Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
    mapIntent.setPackage("com.google.android.apps.maps");
    try {
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/search/?api=1&query="
                    + place.getLatitude() + "," + place.getLongitude()));
            startActivity(browserIntent);
        }
    } catch (ActivityNotFoundException e) {
        Intent browserIntent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/maps/search/?api=1&query="
                + place.getLatitude() + "," + place.getLongitude()));
        startActivity(browserIntent);
    }
});
```

### 3.2. Sharing a Place (ACTION_SEND Implicit Intent)

The Share button on the detail screen lets the user send a place to a friend. Our app does not need to know WhatsApp, e-mail or SMS. It only tells Android "I want to send this text" and Android shows the apps that can do it.

**How it works:** A text is built with the name, description, address and rating of the place. An Intent is created with the ACTION_SEND action, the type text/plain and the text in EXTRA_TEXT. Intent.createChooser() wraps this intent, so Android always shows the app list with the title "Share Place", and the user picks the app to send it with.

```java
// implicit intent ACTION_SEND, the chooser shows apps like whatsapp or mail
btnShare.setOnClickListener(v -> {
    String shareText = "City Guide Recommendation:\n*" + place.getTitle() + "*\n"
            + place.getDescription() + "\nAddress: " + place.getAddress() + "\nRating: ⭐ "
            + place.getRating();
    Intent sendIntent = new Intent();
    sendIntent.setAction(Intent.ACTION_SEND);
    sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
    sendIntent.setType("text/plain");
    Intent shareIntent = Intent.createChooser(sendIntent, "Share Place");
    startActivity(shareIntent);
});
```

### 3.3. Map Tiles (osmdroid and MapTiler)

The map on the main screen is an osmdroid MapView, placed in activity_explore_map.xml like a normal view. A map is made of small square pictures called tiles (256 x 256 pixels). For the current position and zoom level the MapView downloads only the tiles it needs, puts them next to each other and keeps them in a cache so they are not downloaded again.

**How it works:** The tiles come from MapTiler street maps. The tile source MAPTILER is an XYTileSource with the MapTiler address, zoom levels 0 to 20 and the API key at the end of the URL. The key is written in local.properties, build.gradle.kts reads it and puts it into BuildConfig.MAPTILER_API_KEY, so the key is not in the Java code and not on GitHub. Before the map is created, osmdroid gets a User-Agent (tile servers want to know which app is asking) and loads its settings. Then the map starts on the Ege University campus at zoom 15 and two finger zoom is turned on.

**Pins and summary card:** Every place in MockRepository becomes a Marker on the map. Tapping a marker opens the summary card at the bottom with the name, category, rating, distance and the Get Directions and Details buttons. Details opens PlaceDetailActivity and sends the place id as the PLACE_ID extra.

**Long press to add:** A MapEventsOverlay is added under the pins. A long press on an empty part of the map opens the Add Place screen and sends the latitude and longitude of that point as the EXTRA_LAT and EXTRA_LNG extras, so the user does not need to type coordinates.

```java
// map tiles from maptiler, the key comes from local.properties with BuildConfig
private static final OnlineTileSourceBase MAPTILER = new XYTileSource(
        "MapTiler_Streets",
        0, 20, 256, ".png?key=" + BuildConfig.MAPTILER_API_KEY,
        new String[]{
                "https://api.maptiler.com/maps/streets-v2/256/"
        }

// osmdroid needs a user agent and its settings before the map is made
Configuration.getInstance().setUserAgentValue("CityGuide/1.0 (Android)");
Configuration.getInstance().load(getApplicationContext(), getSharedPreferences("osmdroid",
        MODE_PRIVATE));

mapView.setTileSource(MAPTILER);
mapView.setMultiTouchControls(true);
mapView.getController().setZoom(15.0);
// start on the campus
GeoPoint startPoint = new GeoPoint(38.4556, 27.2281);
mapView.getController().setCenter(startPoint);
```

### 3.4. GPS Location

The app uses the location of the phone in four places: the blue dot on the map, the My Location button, the distance on the summary card and the order of the saved places list.

**Permission:** Location is a dangerous permission, so the app asks the user with ActivityCompat.requestPermissions() for ACCESS_FINE_LOCATION when the map opens. The answer comes to onRequestPermissionsResult(). If the user allows it, the blue dot is turned on. The same check is done before every location call, so the app does not crash when the permission is missing.

**Blue dot:** MyLocationNewOverlay draws the user on the map and GpsMyLocationProvider gives it the GPS position. enableFollowLocation() moves the map together with the user. The My Location button moves the map to the blue dot. Inside a building the first GPS fix can take minutes, so if the blue dot has no position yet, the button asks FusedLocationProviderClient.getCurrentLocation(), which also uses Wi-Fi and cell towers and answers in a few seconds. In onPause() the GPS is turned off and in onResume() it is turned on again, so it does not use battery while the screen is not visible.

**Other screens:** Add Place uses FusedLocationProviderClient.getCurrentLocation() to fill the latitude and longitude boxes with a fresh position. Saved Places uses getLastLocation() and sorts the list with Location.distanceBetween(), nearest place first. The same method gives the distance on the summary card, shown in meters or kilometers.

```java
private void enableMyLocation() {
    // permission can come twice so the blue dot is added only once
    if (locationOverlay != null) {
        return;
    }
    GpsMyLocationProvider provider = new GpsMyLocationProvider(this);
    locationOverlay = new MyLocationNewOverlay(provider, mapView);
    locationOverlay.enableMyLocation();
    locationOverlay.enableFollowLocation();
    mapView.getOverlays().add(locationOverlay);
}

private void goToMyLocation() {
    if (ContextCompat.checkSelfPermission(this,
            Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
        setupLocationOverlay();
        return;
    }
    if (locationOverlay == null) {
        enableMyLocation();
    }
    GeoPoint myLocation = locationOverlay != null ? locationOverlay.getMyLocation() : null;
    if (myLocation != null) {
        mapView.getController().animateTo(myLocation);
        mapView.getController().setZoom(16.0);
    } else {
        if (locationOverlay != null) {
            locationOverlay.enableFollowLocation();
        }
        // gps needs time for the first fix (inside a building even minutes)
        // fused location also uses wifi and cell towers so it answers in a few seconds
        askFusedLocation();
    }
}

private void askFusedLocation() {
    try {
        LocationServices.getFusedLocationProviderClient(this)
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        mapView.getController().animateTo(new GeoPoint(location.getLatitude(),
                                location.getLongitude()));
                        mapView.getController().setZoom(16.0);
                    } else {
                        Toast.makeText(this, R.string.location_not_available,
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.location_not_available,
                                Toast.LENGTH_SHORT).show());
    } catch (SecurityException e) {
        Toast.makeText(this, R.string.location_not_available, Toast.LENGTH_SHORT).show();
    }
}
```

### 3.5. Address Search (Geocoding)

Geocoding means turning an address into coordinates, and reverse geocoding is the other way around. CityGuide uses both.

**Address search:** The search box on the map does two things. While the user types, the pins are filtered by name and description. When the user taps the search button (the magnifier inside the box) or the search key of the keyboard, GeoSearch.search() sends the text to the MapTiler geocoding API with HttpURLConnection.

**Background thread:** Android does not allow internet on the main thread, so the request runs on a background thread (ExecutorService). The answer is JSON and it is read with JSONObject and JSONArray: the first item in "features" has "center" as [longitude, latitude] and "place_name". A Handler on the main Looper sends the result back to the UI thread, where a pin is added and the map moves there. If nothing is found or there is no internet, a "No place found" message is shown.

**Reverse geocoding:** On the Add Place screen, after a long press on the map or the Use My Current Location button, the coordinates are turned into an address with the Android Geocoder class. This also runs in a separate thread, and the address box is filled only if the user has not typed anything there yet.

```java
public static void search(String query, Callback callback) {
    Handler main = new Handler(Looper.getMainLooper());
    executor.execute(() -> {
        Result result = doSearch(query);
        // back on the ui thread
        main.post(() -> callback.onResult(result));
    });
}

JSONObject root = new JSONObject(sb.toString());
JSONArray features = root.optJSONArray("features");
if (features == null || features.length() == 0) {
    return null;
}
JSONObject first = features.getJSONObject(0);
// careful longitude comes first
JSONArray center = first.getJSONArray("center");
double lng = center.getDouble(0);
double lat = center.getDouble(1);
String label = first.optString("place_name", first.optString("text", query));
return new Result(lat, lng, label);
```

### 3.6. Category Pins

Each category has its own pin color: Cafe is brown, Study Area is blue, Concert is purple, Exhibition is green and any other category is red. The colors are kept in colors.xml.

**How it works:** There is only one pin drawable, ic_map_pin.xml, which is a white vector pin. pinForCategory() loads it, calls mutate() so this copy does not change the other pins, and setTint() paints it with the color of the category.

**Category filters:** Above the map there are five filters: All, Cafe, Study Area, Concert and Exhibition. They are TextViews with the bg_filter_chip.xml background, which has a normal and a selected look. When one is tapped, setSelected(true) is called on it and setSelected(false) on the others, the chosen category is stored and loadMarkers() draws only the matching pins. The search text and the category filter work together.

```java
// same pin drawable with a different color for each category
// mutate() so the pins dont share the same color
private Drawable pinForCategory(String category) {
    int color;
    if (category.equalsIgnoreCase("Cafe")) {
        color = ContextCompat.getColor(this, R.color.pin_cafe);
    } else if (category.equalsIgnoreCase("Study Area")) {
        color = ContextCompat.getColor(this, R.color.pin_study);
    } else if (category.equalsIgnoreCase("Concert")) {
        color = ContextCompat.getColor(this, R.color.pin_concert);
    } else if (category.equalsIgnoreCase("Exhibition")) {
        color = ContextCompat.getColor(this, R.color.pin_exhibition);
    } else {
        color = ContextCompat.getColor(this, R.color.pin_default);
    }
    Drawable pin = ContextCompat.getDrawable(this, R.drawable.ic_map_pin).mutate();
    pin.setTint(color);
    return pin;
}
```

### 3.7. Photo Upload

On the Add Place screen the user can add a photo to the new place. The Select Photo button opens the gallery with registerForActivityResult() and ActivityResultContracts.GetContent. It starts the gallery and gives the picked image back in a callback, the same idea as startActivityForResult.

**Saving the photo:** The gallery gives back a content URI, and this URI can stop working later. So copyImageToInternal() copies the image into the app's own folder (getFilesDir()), 4096 bytes at a time, and the file path is saved in the place as imageUri. A preview is shown on the form, and the photo is shown at the top of the detail screen. Places without a photo show a default picture.

```java
// opens the gallery and gives back the picked image
private final ActivityResultLauncher<String> photoPicker =
        registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                savedPhotoPath = copyImageToInternal(uri);
                if (savedPhotoPath != null) {
                    ivPreview.setVisibility(View.VISIBLE);
                    ivPreview.setImageURI(Uri.fromFile(new File(savedPhotoPath)));
                    Toast.makeText(this, R.string.photo_saved, Toast.LENGTH_SHORT).show();
                }
            }
        });

// copy the photo into the app folder, the gallery uri stops working later
private String copyImageToInternal(Uri uri) {
    File outFile = new File(getFilesDir(), "place_" + System.currentTimeMillis() + ".jpg");
    try (InputStream in = getContentResolver().openInputStream(uri);
         OutputStream out = new FileOutputStream(outFile)) {
        if (in == null) {
            return null;
        }
        byte[] buffer = new byte[4096];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        return outFile.getAbsolutePath();
    } catch (Exception e) {
        return null;
    }
}
```

### 3.8. Data Persistence and Session

All data is saved with SharedPreferences, and the lists are turned into JSON text with org.json (see MockRepository and JsonConverter in section 2.4). Because of this, favorites, added places and reviews are kept after the app is closed.

**Session:** After login or register, MockRepository.setLoggedIn() saves the id of the user. When the app opens again, AuthActivity calls getLoggedInUser(). If a user is saved, the login screen is skipped and the map opens directly. Log Out removes the saved id and clears the screen stack with FLAG_ACTIVITY_CLEAR_TASK, so the back button cannot go back to the map.

**Screen rotation:** The activities use configChanges in the manifest, so the screen and the typed text are not reset when the phone is rotated.

---

## 4. HOW THE APPLICATION WORKS (SCREEN ARCHITECTURE)

The app has five main activity screens. The screenshots below are taken from the app running on an Android emulator (1080 x 2400 screen), with the location set to the Ege University campus.

### 4.1. Authentication Screen (AuthActivity.java)

Login and registration screen. The user signs in or creates an account and then goes to the Explore Map screen. If the user is already logged in, the app opens the map directly.

<img src="docs/screenshots/auth.png" alt="4.1. Authentication Screen (AuthActivity.java)" width="300">

### 4.2. Explore Map Screen (ExploreMapActivity.java)

The main screen. It shows the map with colored category pins.

- Category Filters: filter the pins by category (All, Cafe, Study Area, Concert, Exhibition). They are normal TextViews with our own background drawable, and only one of them can be selected at a time.
- Search Bar: filter our places by name while typing, or tap the search button inside the box to find any address on the map.
- Summary Card: tap a pin to see a card with the name, rating, distance and buttons.
- Buttons: the plus button opens Add Place, the location button centers on the user, Favorites opens Saved Places, and long press on the map adds a place at that point.
<img src="docs/screenshots/map.png" alt="4.2. Explore Map Screen (ExploreMapActivity.java)" width="300">

### 4.3. Place Detail Screen (PlaceDetailActivity.java)

Shows the place photo, average rating, working hours, address, description, the Get Directions and Share buttons, a favorite button and the list of reviews. The user can add a review with a star rating (RatingBar) and a comment.

<img src="docs/screenshots/detail.png" alt="4.3. Place Detail Screen (PlaceDetailActivity.java)" width="300">

### 4.4. Add Place Screen (AddPlaceActivity.java)

Opens from the plus button or from a long press on the map. The user can pick a photo, use the current location (or the point from the map), and enter the name, category, address and description, then save the place.

<img src="docs/screenshots/addplace.png" alt="4.4. Add Place Screen (AddPlaceActivity.java)" width="300">

### 4.5. Saved Places Screen (SavedPlacesActivity.java)

Shows the places the user marked as favorite and the places this user added, in a RecyclerView list. Places of other users are not shown here. The list is sorted by distance, nearest first, and the places you added have an "Added by you" label. Tapping an item opens its detail screen, and a long press on your own place deletes it after asking (see 5.4).

<img src="docs/screenshots/saved.png" alt="4.5. Saved Places Screen (SavedPlacesActivity.java)" width="300">

---

## 5. EXTRA FEATURES (BEYOND THE REQUIREMENTS)

The project brief lets us add our own features. Besides the required screens and functions, CityGuide has the extra features below. For each one we explain what the user sees and how it works inside the app. Some of them are also explained in section 3 together with their code.

### 5.1. Distance to Each Place

**What the user sees:** When a pin is tapped, the summary card shows how far the place is from the user, for example "398 m away" or "2.4 km away". The Saved Places list is also sorted by distance, so the nearest place is always on top.

**How it works:** The user position comes from the blue dot on the map (MyLocationNewOverlay) or from FusedLocationProviderClient.getLastLocation(). Location.distanceBetween() calculates the distance in meters between the user and the place. Under 1000 meters it is shown in meters, otherwise in kilometers with one decimal (the distance_m and distance_km strings). The list is sorted with Collections.sort() and a Comparator that uses the same distance.

<img src="docs/screenshots/card.png" alt="5.1. Distance to Each Place" width="300">

### 5.2. Search Any Address on the Map

**What the user sees:** The search box does not only filter our own places. If the user writes any address or district, for example "Konak Izmir", and taps the search button inside the box, the map flies there and puts a pin with the full address name ("Konak, Türkiye"). The search key of the phone keyboard and the Enter key of a real keyboard do the same.

**How it works:** GeoSearch.search() sends the text to the MapTiler geocoding API with HttpURLConnection on a background thread and reads the JSON answer with org.json. A Handler brings the result back to the UI thread, where a Marker is added and the map moves there with animateTo(). Before moving, follow mode of the blue dot is turned off with disableFollowLocation(), otherwise the map would jump back to the user at the next GPS update. The My Location button brings the map back to the user (see 3.5).

<img src="docs/screenshots/search.png" alt="5.2. Search Any Address on the Map" width="300">

### 5.3. Automatic Address from the Location

**What the user sees:** On the Add Place screen the user does not need to type coordinates or the address. After "Use My Current Location" or a long press on the map, the latitude, longitude and the address boxes are filled by the app, for example "Erzene, Ege Ünv. 172/95, 35040 Bornova/İzmir".

**How it works:** The coordinates come from FusedLocationProviderClient.getCurrentLocation() or from the long pressed point on the map. The Android Geocoder class turns them into an address (reverse geocoding). Geocoder can be slow, so it runs in a new thread and a Handler on the main Looper writes the result into the box. The address box is filled only if it is still empty, so a text the user already typed is not deleted.

<img src="docs/screenshots/address.png" alt="5.3. Automatic Address from the Location" width="300">

### 5.4. Managing Your Own Places (Delete)

**What the user sees:** Every user sees only their own favorites and their own added places on the Saved Places screen, and the places they added have the label "Added by you". A long press on one of these places opens a dialog that asks "Delete ...? This cannot be undone." with Cancel and Delete buttons. After Delete the place is removed from the list and from the map, and a "Place deleted" message is shown. If the user long presses a place that someone else added, the app shows "You can only delete places you added." and nothing is deleted.

**How it works:** Every place keeps the name of the user who added it in the addedBy field. MockRepository.isMine() compares it with the logged in user (currentUser). SavedPlacesActivity uses isMine() to choose which places to show, and PlaceAdapter uses it for the "Added by you" label. PlaceAdapter has a second listener, OnPlaceLongClickListener, set with setOnLongClickListener() on each row. The activity shows an AlertDialog, and only after the user presses Delete it calls MockRepository.deletePlace(). deletePlace() removes the place from the ArrayList and calls save(), so the place stays deleted after the app is closed. Then the list is loaded again.

```java
// ask first, deleting by mistake would be bad
private void askDelete(Place place) {
    if (!MockRepository.isMine(place)) {
        Toast.makeText(this, R.string.delete_only_own, Toast.LENGTH_SHORT).show();
        return;
    }
    new AlertDialog.Builder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, place.getTitle()))
            .setPositiveButton(R.string.delete, (dialog, which) -> {
                MockRepository.deletePlace(place.getId());
                Toast.makeText(this, R.string.place_deleted, Toast.LENGTH_SHORT).show();
                loadSavedPlaces();
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
}

// delete a place, only called for places the user added
public static void deletePlace(String placeId) {
    for (int i = 0; i < places.size(); i++) {
        if (places.get(i).getId().equals(placeId)) {
            places.remove(i);
            break;
        }
    }
    save();
}

// true if the logged in user added this place
public static boolean isMine(Place place) {
    return currentUser != null && place.getAddedBy() != null
            && place.getAddedBy().equalsIgnoreCase(currentUser.getUsername());
}
```

<img src="docs/screenshots/delete.png" alt="5.4. Managing Your Own Places (Delete)" width="300">

### 5.5. Data Kept After the App Is Closed

**What the user sees:** Added places, reviews, favorites, deleted places and new accounts are all still there when the app is opened again, and the user does not have to log in every time.

**How it works:** The brief allows keeping everything in an ArrayList, which would be lost when the app closes. We keep the ArrayLists, but after every change MockRepository.save() writes them as JSON text to SharedPreferences, and load() reads them back when the app starts. The id of the logged in user is saved too, so the login screen is skipped until Log Out (see 2.4 and 3.8).

### 5.6. Directions Also Without Google Maps

**What the user sees:** Get Directions always works. If Google Maps is not installed on the phone, the route opens in the web browser instead.

**How it works:** resolveActivity() checks if there is an app for the Google Maps intent. If there is none, a second ACTION_VIEW intent opens the Google Maps web address with the coordinates (see 3.1).

### 5.7. Photos That Do Not Get Lost

**What the user sees:** The photo picked for a new place is still shown on the detail screen after the app is restarted, even if the photo is deleted from the gallery.

**How it works:** The gallery only gives a temporary content URI. copyImageToInternal() copies the image into the app's own folder and the file path is saved in the place (see 3.7).

### 5.8. Live Rating and Review Date

**What the user sees:** After a review is submitted, it appears at the end of the list right away with the date of today, and the average rating of the place on the detail screen, on the map card and in the list changes immediately.

**How it works:** MockRepository.addReview() adds the review and calculates the new average of all ratings of that place. The date is made with SimpleDateFormat("yyyy-MM-dd"). ReviewAdapter shows the new row with notifyItemInserted(), so the whole list is not drawn again.

### 5.9. Screens Made for New Android Versions

**What the user sees:** On new phones the titles, the search box and the buttons are never hidden under the status bar or the navigation bar, and the status bar icons (clock, battery) stay visible on our light background. When the summary card opens on the map, the two round buttons move up above the card instead of being covered by it.

**How it works:** Since Android 15, apps are drawn behind the system bars (edge-to-edge). Our InsetsHelper class reads the size of the system bars with ViewCompat.setOnApplyWindowInsetsListener() and adds it as padding to the screen, and android:windowLightStatusBar in the theme makes the status bar icons dark. In activity_explore_map.xml the round buttons are constrained to the top of the summary card with ConstraintLayout. When the card is hidden (GONE), layout_goneMarginBottom puts them back at the bottom of the screen.

---

## 6. CONCLUSION & EVALUATION

CityGuide covers all the requirements of the project. It has five screens, a map with GPS and category pins, category filtering, address search, place details with reviews and star ratings, adding places with a photo, and a favorites list where users manage the places they added.

It also uses two implicit intents (Google Maps directions and ACTION_SEND sharing) and a RecyclerView for the lists. The data is saved with org.json and SharedPreferences, so it is kept after the app is closed, and the screens are not reset on rotation. On top of the requirements it has the extra features in section 5, like the distance to each place, searching any address, automatic address filling and deleting your own places.

While building the app we learned how to work with the osmdroid map, location services, implicit intents, RecyclerView adapters and local data storage. Possible future work includes a real back-end server, user photos from the camera and push notifications for nearby events.
