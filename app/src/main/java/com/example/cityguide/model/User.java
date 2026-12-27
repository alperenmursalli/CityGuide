package com.example.cityguide.model;

import java.util.ArrayList;
import java.util.List;

// user class, keeps the login info of one account
public class User {
    private String id;
    private String username;
    private String email;
    // plain text, its only a course project
    private String password;
    // ids of the places this user marked as favorite, every user has its own list
    private List<String> favoritePlaceIds;

    public User(String id, String username, String email, String password) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.favoritePlaceIds = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public List<String> getFavoritePlaceIds() { return favoritePlaceIds; }

    public boolean isFavorite(String placeId) {
        return favoritePlaceIds.contains(placeId);
    }

    // add if it is not there, remove if it already is
    public void toggleFavorite(String placeId) {
        if (favoritePlaceIds.contains(placeId)) {
            favoritePlaceIds.remove(placeId);
        } else {
            favoritePlaceIds.add(placeId);
        }
    }
}
