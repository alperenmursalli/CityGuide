package com.example.cityguide.data

import com.example.cityguide.model.Place
import com.example.cityguide.model.Review
import com.example.cityguide.model.User

/**
 * Uygulamanın bellek içi (in-memory) veri deposu ve mock repository katmanı.
 * Hazır örnek verileri ve CRUD benzeri yardımcı metotları barındırır.
 */
object MockRepository {
    val users = mutableListOf(
        User("1", "alperen", "alperen@mail.com", "123456"),
        User("2", "ozgur", "ozgur@mail.com", "123456")
    )

    var currentUser: User? = users[0]

    val places = mutableListOf(
        Place(
            id = "1",
            title = "Kampus Kafe",
            category = "Kafe",
            latitude = 38.4556,
            longitude = 27.2281,
            address = "Ege Üniversitesi Kampüsü, Bornova/İzmir",
            workingHours = "08:00 - 22:00",
            rating = 4.5f,
            imageRes = android.R.drawable.ic_menu_gallery,
            description = "Öğrencilerin buluşma noktası, harika kahveler ve sıcak ortam.",
            reviews = mutableListOf(
                Review("r1", "1", "alperen", 5.0f, "Kahveleri muhteşem!", "2026-12-01")
            ),
            isFavorite = true
        ),
        Place(
            id = "2",
            title = "Merkezi Kütüphane Çalışma Salonu",
            category = "Çalışma Alanı",
            latitude = 38.4570,
            longitude = 27.2250,
            address = "Merkez Kütüphane, Bornova/İzmir",
            workingHours = "07:00 - 23:00",
            rating = 4.8f,
            imageRes = android.R.drawable.ic_menu_agenda,
            description = "Sessiz, geniş çalışma masaları ve hızlı internet.",
            reviews = mutableListOf(
                Review("r2", "2", "oguzhan", 5.0f, "Çok sessiz ve verimli bir ortam.", "2026-12-02")
            ),
            isFavorite = false
        ),
        Place(
            id = "3",
            title = "Kampüs Konser Alanı",
            category = "Konser",
            latitude = 38.4530,
            longitude = 27.2300,
            address = "Kültür Merkezi Önü, Bornova/İzmir",
            workingHours = "18:00 - 23:30",
            rating = 4.2f,
            imageRes = android.R.drawable.ic_media_play,
            description = "Yıl sonu şenlikleri ve canlı müzik etkinliklerinin merkezi.",
            reviews = mutableListOf(),
            isFavorite = false
        ),
        Place(
            id = "4",
            title = "Güzel Sanatlar Sergi Salonu",
            category = "Sergi",
            latitude = 38.4545,
            longitude = 27.2265,
            address = "Sanat Fakültesi, Bornova/İzmir",
            workingHours = "09:00 - 17:00",
            rating = 4.6f,
            imageRes = android.R.drawable.ic_menu_slideshow,
            description = "Öğrenci ve akademisyenlerin resim ve heykel sergileri.",
            reviews = mutableListOf(),
            isFavorite = true
        )
    )

    fun addPlace(place: Place) {
        places.add(0, place)
    }

    fun addReview(placeId: String, review: Review) {
        val place = places.find { it.id == placeId }
        place?.let {
            it.reviews.add(review)
            val total = it.reviews.sumOf { r -> r.rating.toDouble() }
            it.rating = (total / it.reviews.size).toFloat()
        }
    }

    fun toggleFavorite(placeId: String) {
        val place = places.find { it.id == placeId }
        place?.let {
            it.isFavorite = !it.isFavorite
        }
    }
}
