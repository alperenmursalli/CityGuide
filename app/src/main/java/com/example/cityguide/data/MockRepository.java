package com.example.cityguide.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.cityguide.model.Place;
import com.example.cityguide.model.Review;
import com.example.cityguide.model.User;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
                    .putString(KEY_CURRENT_USER, currentUser != null ? currentUser.getId() : null)
                    .apply();
        } catch (JSONException e) {
        }
    }

    // remember the user so next time the login screen is skipped
    public static void setLoggedIn(User user) {
        currentUser = user;
        if (prefs != null) {
            prefs.edit().putString(KEY_LOGGED_IN, user != null ? user.getId() : null).apply();
        }
        save();
    }

    public static void logout() {
        if (prefs != null) {
            prefs.edit().remove(KEY_LOGGED_IN).apply();
        }
    }

    public static User getLoggedInUser() {
        if (prefs == null) {
            return null;
        }
        return findUserById(prefs.getString(KEY_LOGGED_IN, null));
    }

    public static void addUser(User user) {
        users.add(user);
        save();
    }

    public static void addPlace(Place place) {
        places.add(0, place);
        save();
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

    // favorite on or off, stored on the logged in user so every user has its own favorites
    public static void toggleFavorite(String placeId) {
        if (currentUser != null) {
            currentUser.toggleFavorite(placeId);
        }
        save();
    }

    // true if the logged in user marked this place as favorite
    public static boolean isFavorite(Place place) {
        return currentUser != null && currentUser.isFavorite(place.getId());
    }

    private static User findUserById(String id) {
        if (id == null) {
            return null;
        }
        for (User u : users) {
            if (u.getId().equals(id)) {
                return u;
            }
        }
        return null;
    }

    private static List<User> defaultUsers() {
        User alperen = new User("1", "alperen", "alperen@mail.com", "123456");
        // sample favorites so this account starts with something, ozgur starts empty
        alperen.getFavoritePlaceIds().add("1");
        alperen.getFavoritePlaceIds().add("4");
        User ozgur = new User("2", "ozgur", "ozgur@mail.com", "123456");
        return new ArrayList<>(Arrays.asList(alperen, ozgur));
    }

    // sample places around the ege university campus
    private static List<Place> defaultPlaces() {
        return new ArrayList<>(Arrays.asList(
                new Place(
                        "1",
                        "Campus Cafe",
                        "Cafe",
                        38.4556,
                        27.2281,
                        "Ege University Campus, Bornova/Izmir",
                        "08:00 - 22:00",
                        4.5f,
                        android.R.drawable.ic_menu_gallery,
                        "Student meeting point with coffee and food.",
                        new ArrayList<>(Arrays.asList(
                                new Review("r1", "1", "alperen", 5.0f, "Great coffee!", "2026-12-01")
                        )),
                        "Admin"
                ),
                new Place(
                        "2",
                        "Central Library Study Hall",
                        "Study Area",
                        38.4570,
                        27.2250,
                        "Central Library, Bornova/Izmir",
                        "07:00 - 23:00",
                        4.8f,
                        android.R.drawable.ic_menu_agenda,
                        "Quiet environment with desks and internet.",
                        new ArrayList<>(Arrays.asList(
                                new Review("r2", "2", "oguzhan", 5.0f, "Quiet study place.", "2026-12-02")
                        )),
                        "Admin"
                ),
                new Place(
                        "3",
                        "Campus Concert Area",
                        "Concert",
                        38.4530,
                        27.2300,
                        "Cultural Center, Bornova/Izmir",
                        "18:00 - 23:30",
                        4.2f,
                        android.R.drawable.ic_media_play,
                        "Outdoor concerts and student festivals.",
                        new ArrayList<>(),
                        "Admin"
                ),
                new Place(
                        "4",
                        "Fine Arts Exhibition Hall",
                        "Exhibition",
                        38.4545,
                        27.2265,
                        "Faculty of Fine Arts, Bornova/Izmir",
                        "09:00 - 17:00",
                        4.6f,
                        android.R.drawable.ic_menu_slideshow,
                        "Student painting and art gallery.",
                        new ArrayList<>(),
                        "Admin"
                )
        ));
    }
}
