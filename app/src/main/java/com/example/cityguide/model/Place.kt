package com.example.cityguide.model

/**
 * Şehir rehberindeki mekan ve etkinlik noktalarını temsil eden veri modeli.
 */
data class Place(
    val id: String,
    val title: String,
    val category: String, // "Kafe", "Çalışma Alanı", "Konser", "Sergi"
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val workingHours: String,
    var rating: Float,
    val imageRes: Int,
    val description: String,
    val reviews: MutableList<Review> = mutableListOf(),
    var isFavorite: Boolean = false,
    val addedBy: String = "Admin"
)
