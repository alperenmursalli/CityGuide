package com.example.cityguide.data;

import com.example.cityguide.model.Place;
import com.example.cityguide.model.Review;
import com.example.cityguide.model.User;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

// turns our objects into json text and back with org.json (JSONObject, JSONArray)
// shared preferences can only keep simple values like strings so we need this
public class JsonConverter {

    public static String placesToJson(List<Place> places) throws JSONException {
        JSONArray array = new JSONArray();
        for (Place place : places) {
            array.put(placeToJson(place));
        }
        return array.toString();
    }

    public static List<Place> placesFromJson(String json) throws JSONException {
        JSONArray array = new JSONArray(json);
        List<Place> places = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            places.add(placeFromJson(array.getJSONObject(i)));
        }
        return places;
    }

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
                obj.optString("addedBy", "Admin")
        );
        if (obj.has("imageUri") && !obj.isNull("imageUri")) {
            place.setImageUri(obj.getString("imageUri"));
        }
        return place;
    }

    private static JSONObject reviewToJson(Review review) throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", review.getId());
        obj.put("placeId", review.getPlaceId());
        obj.put("username", review.getUsername());
        obj.put("rating", (double) review.getRating());
        obj.put("comment", review.getComment());
        obj.put("date", review.getDate());
        return obj;
    }

    private static Review reviewFromJson(JSONObject obj) throws JSONException {
        return new Review(
                obj.getString("id"),
                obj.optString("placeId", ""),
                obj.optString("username", ""),
                (float) obj.optDouble("rating", 0.0),
                obj.optString("comment", ""),
                obj.optString("date", "")
        );
    }

    public static String usersToJson(List<User> users) throws JSONException {
        JSONArray array = new JSONArray();
        for (User user : users) {
            JSONObject obj = new JSONObject();
            obj.put("id", user.getId());
            obj.put("username", user.getUsername());
            obj.put("email", user.getEmail());
            obj.put("password", user.getPassword());
            // each user keeps its own favorite place ids
            JSONArray favorites = new JSONArray();
            for (String placeId : user.getFavoritePlaceIds()) {
                favorites.put(placeId);
            }
            obj.put("favoritePlaceIds", favorites);
            array.put(obj);
        }
        return array.toString();
    }

    public static List<User> usersFromJson(String json) throws JSONException {
        JSONArray array = new JSONArray(json);
        List<User> users = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            User user = new User(
                    obj.getString("id"),
                    obj.getString("username"),
                    obj.optString("email", ""),
                    obj.getString("password")
            );
            JSONArray favorites = obj.optJSONArray("favoritePlaceIds");
            if (favorites != null) {
                for (int j = 0; j < favorites.length(); j++) {
                    user.getFavoritePlaceIds().add(favorites.getString(j));
                }
            }
            users.add(user);
        }
        return users;
    }
}
