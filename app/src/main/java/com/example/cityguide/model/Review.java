package com.example.cityguide.model;

/**
 * Kullanıcıların mekanlara bıraktığı yorum ve puanı tutan Java veri modeli.
 */
public class Review {
    private String id;
    private String placeId;
    private String username;
    private float rating;
    private String comment;
    private String date;

    public Review(String id, String placeId, String username, float rating,
                  String comment, String date) {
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
