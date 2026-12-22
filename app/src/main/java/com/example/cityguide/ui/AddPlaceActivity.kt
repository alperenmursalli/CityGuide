package com.example.cityguide.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cityguide.R
import com.example.cityguide.data.MockRepository
import com.example.cityguide.model.Place

/**
 * Yeni Mekan ve Etkinlik Ekleme Ekranı.
 * Kullanıcıların haritaya yeni nokta veya etkinlik tanımlamasını sağlar.
 */
class AddPlaceActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_place)

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etCategory = findViewById<EditText>(R.id.etCategory)
        val etDescription = findViewById<EditText>(R.id.etDescription)
        val etAddress = findViewById<EditText>(R.id.etAddress)
        val etLat = findViewById<EditText>(R.id.etLat)
        val etLng = findViewById<EditText>(R.id.etLng)
        val btnUseLocation = findViewById<Button>(R.id.btnUseLocation)
        val btnSave = findViewById<Button>(R.id.btnSave)

        btnUseLocation.setOnClickListener {
            etLat.setText("38.4556")
            etLng.setText("27.2281")
            etAddress.setText("Ege Üniversitesi Kampüsü, Bornova/İzmir")
            Toast.makeText(this, "Mevcut konum (Ege Kampüs) uygulandı", Toast.LENGTH_SHORT).show()
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val category = etCategory.text.toString().trim().ifEmpty { "Kafe" }
            val description = etDescription.text.toString().trim()
            val address = etAddress.text.toString().trim()
            val lat = etLat.text.toString().toDoubleOrNull() ?: 38.4556
            val lng = etLng.text.toString().toDoubleOrNull() ?: 27.2281

            if (title.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Lütfen mekan adı ve adres girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newPlace = Place(
                id = System.currentTimeMillis().toString(),
                title = title,
                category = category,
                latitude = lat,
                longitude = lng,
                address = address,
                workingHours = "09:00 - 21:00",
                rating = 5.0f,
                imageRes = android.R.drawable.ic_menu_gallery,
                description = description.ifEmpty { "Kullanıcı tarafından eklenen yeni mekan." },
                addedBy = MockRepository.currentUser?.username ?: "Kullanıcı"
            )

            MockRepository.addPlace(newPlace)
            Toast.makeText(this, "Mekan başarıyla eklendi!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
