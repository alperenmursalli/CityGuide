package com.example.cityguide.model

/**
 * Kullanıcıların mekanlara bıraktığı yorum ve puan modelini temsil eder.
 */
data class Review(
    val id: String,
    val placeId: String,
    val username: String,
    val rating: Float,
    val comment: String,
    val date: String
)
