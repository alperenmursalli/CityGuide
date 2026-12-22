package com.example.cityguide.model

/**
 * Kullanıcı kimlik doğrulama ve profil bilgisini tutan veri modeli.
 */
data class User(
    val id: String,
    val username: String,
    val email: String,
    val password: String
)
