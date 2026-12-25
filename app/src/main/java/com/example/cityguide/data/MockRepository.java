package com.example.cityguide.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.cityguide.model.Place;
import com.example.cityguide.model.Review;
import com.example.cityguide.model.User;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// data store for the app, saved to sharedpreferences with gson so it survives restarts
public class MockRepository {

    private static final String PREFS = "cityguide_store";
    private static final String KEY_PLACES = "places_json";
    private static final String KEY_USERS = "users_json";
    private static final String KEY_CURRENT_USER = "current_user_id";
    private static final String KEY_LOGGED_IN = "logged_in_user_id";

    private static final Gson gson = new Gson();
    private static SharedPreferences prefs;

    public static List<User> users = new ArrayList<>(defaultUsers());
    public static List<Place> places = new ArrayList<>(defaultPlaces());
    public static User currentUser = users.get(0);

    // persistence

    // load saved data, or use the default seed data on first launch
    public static void load(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        String placesJson = prefs.getString(KEY_PLACES, null);
        String usersJson = prefs.getString(KEY_USERS, null);

        if (placesJson == null || usersJson == null) {
            // first launch: persist the seed data
            save();
            return;
        }

        Type placeListType = new TypeToken<ArrayList<Place>>() {}.getType();
        Type userListType = new TypeToken<ArrayList<User>>() {}.getType();

        List<Place> savedPlaces = gson.fromJson(placesJson, placeListType);
        List<User> savedUsers = gson.fromJson(usersJson, userListType);

        if (savedPlaces != null) {
            places = savedPlaces;
        }
        if (savedUsers != null && !savedUsers.isEmpty()) {
            users = savedUsers;
        }

        String currentId = prefs.getString(KEY_CURRENT_USER, null);
        currentUser = findUserById(currentId);
        if (currentUser == null) {
            currentUser = users.get(0);
        }
    }

    public static void save() {
        if (prefs == null) {
            return; // not initialised yet
        }
        prefs.edit()
                .putString(KEY_PLACES, gson.toJson(places))
                .putString(KEY_USERS, gson.toJson(users))
                .putString(KEY_CURRENT_USER, currentUser != null ? currentUser.getId() : null)
                .apply();
    }

    // session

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

    // returns the logged in user, or null if nobody is logged in
    public static User getLoggedInUser() {
        if (prefs == null) {
            return null;
        }
        return findUserById(prefs.getString(KEY_LOGGED_IN, null));
    }

    // add / update data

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
                place.setRating((float) (total / place.getReviews().size()));
                break;
            }
        }
        save();
    }

    public static void toggleFavorite(String placeId) {
        for (Place place : places) {
            if (place.getId().equals(placeId)) {
                place.setFavorite(!place.isFavorite());
                break;
            }
        }
        save();
    }

    // helpers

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
        return new ArrayList<>(Arrays.asList(
                new User("1", "alperen", "alperen@mail.com", "123456"),
                new User("2", "ozgur", "ozgur@mail.com", "123456")
        ));
    }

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
                        true,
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
                        false,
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
                        false,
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
                        true,
                        "Admin"
                )
        ));
    }
}
