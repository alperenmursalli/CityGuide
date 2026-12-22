package com.example.cityguide.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.cityguide.R
import com.example.cityguide.data.MockRepository
import com.example.cityguide.model.Place
import com.google.android.material.chip.Chip
import com.google.android.material.floatingactionbutton.FloatingActionButton
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

import java.util.Locale

/**
 * Keşfet - Harita Görünümü Ekranı.
 * OpenStreetMap (osmdroid) ve GPS konum servisi ile mekanları haritada gösterir,
 * arama ve kategori filtrelemesi sunar.
 */
class ExploreMapActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var cardSummary: CardView
    private lateinit var tvPlaceTitle: TextView
    private lateinit var tvPlaceCategory: TextView
    private lateinit var tvPlaceAddress: TextView
    private lateinit var btnDetails: Button
    private lateinit var etSearch: EditText
    private lateinit var btnSaved: Button
    private lateinit var fabAdd: FloatingActionButton

    private var selectedPlace: Place? = null
    private val markers = mutableListOf<Marker>()
    private var currentCategoryFilter: String = "Tümü"
    private var searchQuery: String = ""
    private var locationOverlay: MyLocationNewOverlay? = null

    companion object {
        private const val REQUEST_LOCATION_PERMISSION = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().userAgentValue = packageName
        Configuration.getInstance().load(applicationContext, getPreferences(MODE_PRIVATE))
        setContentView(R.layout.activity_explore_map)

        mapView = findViewById(R.id.mapView)
        cardSummary = findViewById(R.id.cardSummary)
        tvPlaceTitle = findViewById(R.id.tvPlaceTitle)
        tvPlaceCategory = findViewById(R.id.tvPlaceCategory)
        tvPlaceAddress = findViewById(R.id.tvPlaceAddress)
        btnDetails = findViewById(R.id.btnDetails)
        etSearch = findViewById(R.id.etSearch)
        btnSaved = findViewById(R.id.btnSaved)
        fabAdd = findViewById(R.id.fabAdd)

        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        val mapController = mapView.controller
        mapController.setZoom(15.0)
        val startPoint = GeoPoint(38.4556, 27.2281)
        mapController.setCenter(startPoint)

        setupLocationOverlay()
        setupChips()
        setupSearch()
        loadMarkers()

        btnSaved.setOnClickListener {
            startActivity(Intent(this, SavedPlacesActivity::class.java))
        }

        fabAdd.setOnClickListener {
            startActivity(Intent(this, AddPlaceActivity::class.java))
        }

        btnDetails.setOnClickListener {
            selectedPlace?.let { place ->
                val intent = Intent(this, PlaceDetailActivity::class.java)
                intent.putExtra("PLACE_ID", place.id)
                startActivity(intent)
            }
        }
    }

    private fun setupLocationOverlay() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                REQUEST_LOCATION_PERMISSION
            )
        }
    }

    private fun enableMyLocation() {
        val provider = GpsMyLocationProvider(this)
        locationOverlay = MyLocationNewOverlay(provider, mapView)
        locationOverlay?.enableMyLocation()
        locationOverlay?.enableFollowLocation()
        locationOverlay?.let { mapView.overlays.add(it) }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_LOCATION_PERMISSION && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation()
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
        locationOverlay?.enableMyLocation()
        loadMarkers()
    }

    override fun onPause() {
        super.onPause()
        locationOverlay?.disableMyLocation()
        mapView.onPause()
    }

    private fun loadMarkers() {
        for (m in markers) {
            mapView.overlays.remove(m)
        }
        markers.clear()

        val filtered = MockRepository.places.filter { place ->
            val matchesCategory = currentCategoryFilter == "Tümü" || place.category.equals(currentCategoryFilter, ignoreCase = true)
            val matchesSearch = place.title.contains(searchQuery, ignoreCase = true) || place.description.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }

        for (place in filtered) {
            val marker = Marker(mapView)
            marker.position = GeoPoint(place.latitude, place.longitude)
            marker.title = place.title
            marker.snippet = "${place.category} - Puan: ${place.rating}"
            marker.setOnMarkerClickListener { m, _ ->
                selectedPlace = place
                showSummaryCard(place)
                m.showInfoWindow()
                true
            }
            mapView.overlays.add(marker)
            markers.add(marker)
        }
        mapView.invalidate()
    }

    private fun showSummaryCard(place: Place) {
        cardSummary.visibility = View.VISIBLE
        tvPlaceTitle.text = place.title
        tvPlaceCategory.text = "${place.category} • ⭐ ${String.format(Locale.US, "%.1f", place.rating)}"
        tvPlaceAddress.text = place.address
    }

    private fun setupChips() {
        findViewById<Chip>(R.id.chipAll).setOnClickListener { currentCategoryFilter = "Tümü"; loadMarkers() }
        findViewById<Chip>(R.id.chipCafe).setOnClickListener { currentCategoryFilter = "Kafe"; loadMarkers() }
        findViewById<Chip>(R.id.chipStudy).setOnClickListener { currentCategoryFilter = "Çalışma Alanı"; loadMarkers() }
        findViewById<Chip>(R.id.chipConcert).setOnClickListener { currentCategoryFilter = "Konser"; loadMarkers() }
        findViewById<Chip>(R.id.chipExhibition).setOnClickListener { currentCategoryFilter = "Sergi"; loadMarkers() }
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s.toString()
                loadMarkers()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
}
