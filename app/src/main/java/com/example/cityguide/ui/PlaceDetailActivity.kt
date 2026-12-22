package com.example.cityguide.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cityguide.R
import com.example.cityguide.adapter.ReviewAdapter
import com.example.cityguide.data.MockRepository
import com.example.cityguide.model.Place
import com.example.cityguide.model.Review

/**
 * Mekan/Etkinlik Detay Ekranı.
 * Ortalama puan, adres, çalışma saatleri, implicit intent ile harita yol tarifi & paylaşım
 * ve yorum/puan ekleme işlevlerini sunar.
 */
class PlaceDetailActivity : AppCompatActivity() {

    private lateinit var place: Place

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_place_detail)

        val placeId = intent.getStringExtra("PLACE_ID")
        val found = MockRepository.places.find { it.id == placeId }
        if (found == null) {
            Toast.makeText(this, "Mekan bulunamadı", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        place = found

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        val tvCategoryRating = findViewById<TextView>(R.id.tvCategoryRating)
        val tvAddress = findViewById<TextView>(R.id.tvAddress)
        val tvHours = findViewById<TextView>(R.id.tvHours)
        val tvDescription = findViewById<TextView>(R.id.tvDescription)
        val btnDirections = findViewById<Button>(R.id.btnDirections)
        val btnShare = findViewById<Button>(R.id.btnShare)
        val btnFavorite = findViewById<Button>(R.id.btnFavorite)
        val rvReviews = findViewById<RecyclerView>(R.id.rvReviews)
        val etRating = findViewById<EditText>(R.id.etRating)
        val etComment = findViewById<EditText>(R.id.etComment)
        val btnAddReview = findViewById<Button>(R.id.btnAddReview)

        tvTitle.text = place.title
        tvCategoryRating.text = "${place.category} • ⭐ ${place.rating}"
        tvAddress.text = "Adres: ${place.address}"
        tvHours.text = "Çalışma Saatleri: ${place.workingHours}"
        tvDescription.text = place.description

        fun updateFavoriteButton() {
            btnFavorite.text = if (place.isFavorite) "Favorilerden Çıkar" else "Favorilere Ekle"
        }
        updateFavoriteButton()

        btnFavorite.setOnClickListener {
            MockRepository.toggleFavorite(place.id)
            updateFavoriteButton()
            Toast.makeText(this, if (place.isFavorite) "Favorilere eklendi" else "Favorilerden çıkarıldı", Toast.LENGTH_SHORT).show()
        }

        // Implicit Intent: Yol Tarifi Al (Google Maps)
        btnDirections.setOnClickListener {
            val gmmIntentUri = Uri.parse("geo:${place.latitude},${place.longitude}?q=${Uri.encode(place.title)}")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            try {
                if (mapIntent.resolveActivity(packageManager) != null) {
                    startActivity(mapIntent)
                } else {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${place.latitude},${place.longitude}"))
                    startActivity(browserIntent)
                }
            } catch (_: ActivityNotFoundException) {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${place.latitude},${place.longitude}"))
                startActivity(browserIntent)
            }
        }

        // Implicit Intent: Veri Paylaşımı (WhatsApp, Email vb.)
        btnShare.setOnClickListener {
            val shareText = "Şehir Rehberi Önerisi:\n*${place.title}*\n${place.description}\nAdres: ${place.address}\nPuan: ⭐ ${place.rating}"
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, "Mekanı Paylaş")
            startActivity(shareIntent)
        }

        rvReviews.layoutManager = LinearLayoutManager(this)
        fun loadReviews() {
            rvReviews.adapter = ReviewAdapter(place.reviews)
            tvCategoryRating.text = "${place.category} • ⭐ ${place.rating}"
        }
        loadReviews()

        btnAddReview.setOnClickListener {
            val ratingStr = etRating.text.toString().trim()
            val comment = etComment.text.toString().trim()

            val rating = ratingStr.toFloatOrNull() ?: 5.0f
            if (rating < 1.0f || rating > 5.0f) {
                Toast.makeText(this, "Puan 1 ile 5 arasında olmalıdır", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (comment.isEmpty()) {
                Toast.makeText(this, "Lütfen yorum yazın", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val username = MockRepository.currentUser?.username ?: "Misafir"
            val newReview = Review(
                id = System.currentTimeMillis().toString(),
                placeId = place.id,
                username = username,
                rating = rating,
                comment = comment,
                date = "Bugün"
            )
            MockRepository.addReview(place.id, newReview)
            etRating.text.clear()
            etComment.text.clear()
            loadReviews()
            Toast.makeText(this, "Yorumunuz eklendi", Toast.LENGTH_SHORT).show()
        }
    }
}
