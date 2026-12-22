package com.example.cityguide.data;

import com.example.cityguide.model.Place;
import com.example.cityguide.model.Review;
import com.example.cityguide.model.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Uygulamanın bellek içi (in-memory) veri deposu ve mock repository katmanı.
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
                    "Kampus Kafe",
                    "Kafe",
                    38.4556,
                    27.2281,
                    "Ege Üniversitesi Kampüsü, Bornova/İzmir",
                    "08:00 - 22:00",
                    4.5f,
                    android.R.drawable.ic_menu_gallery,
                    "Öğrencilerin buluşma noktası, harika kahveler ve sıcak ortam.",
                    new ArrayList<>(Arrays.asList(
                            new Review("r1", "1", "alperen", 5.0f, "Kahveleri muhteşem!", "2026-12-01")
                    )),
                    true,
                    "Admin"
            ),
            new Place(
                    "2",
                    "Merkezi Kütüphane Çalışma Salonu",
                    "Çalışma Alanı",
                    38.4570,
                    27.2250,
                    "Merkez Kütüphane, Bornova/İzmir",
                    "07:00 - 23:00",
                    4.8f,
                    android.R.drawable.ic_menu_agenda,
                    "Sessiz, geniş çalışma masaları ve hızlı internet.",
                    new ArrayList<>(Arrays.asList(
                            new Review("r2", "2", "oguzhan", 5.0f, "Çok sessiz ve verimli bir ortam.", "2026-12-02")
                    )),
                    false,
                    "Admin"
            ),
            new Place(
                    "3",
                    "Kampüs Konser Alanı",
                    "Konser",
                    38.4530,
                    27.2300,
                    "Kültür Merkezi Önü, Bornova/İzmir",
                    "18:00 - 23:30",
                    4.2f,
                    android.R.drawable.ic_media_play,
                    "Yıl sonu şenlikleri ve canlı müzik etkinliklerinin merkezi.",
                    new ArrayList<>(),
                    false,
                    "Admin"
            ),
            new Place(
                    "4",
                    "Güzel Sanatlar Sergi Salonu",
                    "Sergi",
                    38.4545,
                    27.2265,
                    "Sanat Fakültesi, Bornova/İzmir",
                    "09:00 - 17:00",
                    4.6f,
                    android.R.drawable.ic_menu_slideshow,
                    "Öğrenci ve akademisyenlerin resim ve heykel sergileri.",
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
