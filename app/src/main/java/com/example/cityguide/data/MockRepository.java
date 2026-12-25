package com.example.cityguide.data;

import com.example.cityguide.model.Place;
import com.example.cityguide.model.Review;
import com.example.cityguide.model.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * In-memory repository layer managing data persistence and mock objects.
 */
public class MockRepository {

    public static List<User> users = new ArrayList<>(Arrays.asList(
            new User("1", "alperen", "alperen@mail.com", "123456"),
            new User("2", "ozgur", "ozgur@mail.com", "123456")
    ));

    public static User currentUser = users.get(0);

    public static List<Place> places = new ArrayList<>(Arrays.asList(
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
                    "Student meeting point with great coffee and warm atmosphere.",
                    new ArrayList<>(Arrays.asList(
                            new Review("r1", "1", "alperen", 5.0f, "Amazing coffee!", "2026-12-01")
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
                    "Quiet environment with spacious desks and fast Wi-Fi.",
                    new ArrayList<>(Arrays.asList(
                            new Review("r2", "2", "oguzhan", 5.0f, "Very quiet and productive space.", "2026-12-02")
                    )),
                    false,
                    "Admin"
            ),
            new Place(
                    "3",
                    "Campus Concert Grounds",
                    "Concert",
                    38.4530,
                    27.2300,
                    "In front of Cultural Center, Bornova/Izmir",
                    "18:00 - 23:30",
                    4.2f,
                    android.R.drawable.ic_media_play,
                    "Center of year-end festivals and live music events.",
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
                    "Art and sculpture exhibitions by students and faculty.",
                    new ArrayList<>(),
                    true,
                    "Admin"
            )
    ));

    public static void addPlace(Place place) {
        places.add(0, place);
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
    }

    public static void toggleFavorite(String placeId) {
        for (Place place : places) {
            if (place.getId().equals(placeId)) {
                place.setFavorite(!place.isFavorite());
                break;
            }
        }
    }
}
