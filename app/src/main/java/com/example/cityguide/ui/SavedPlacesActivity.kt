package com.example.cityguide.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cityguide.R
import com.example.cityguide.adapter.PlaceAdapter
import com.example.cityguide.data.MockRepository

/**
 * Favori ve Eklenen Mekanlar Ekranı.
 * Kullanıcının favorilediği ve sisteme eklediği mekanları listeler.
 */
class SavedPlacesActivity : AppCompatActivity() {

    private lateinit var rvSaved: RecyclerView
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_places)

        rvSaved = findViewById(R.id.rvSaved)
        tvEmpty = findViewById(R.id.tvEmpty)
        rvSaved.layoutManager = LinearLayoutManager(this)
    }

    override fun onResume() {
        super.onResume()
        loadSavedPlaces()
    }

    private fun loadSavedPlaces() {
        val saved = MockRepository.places.filter { it.isFavorite || it.addedBy != "Admin" }
        if (saved.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            rvSaved.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            rvSaved.visibility = View.VISIBLE
            rvSaved.adapter = PlaceAdapter(saved) { place ->
                val intent = Intent(this, PlaceDetailActivity::class.java)
                intent.putExtra("PLACE_ID", place.id)
                startActivity(intent)
            }
        }
    }
}
