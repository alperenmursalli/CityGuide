package com.example.cityguide.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.cityguide.R;
import com.example.cityguide.data.MockRepository;
import com.example.cityguide.model.Place;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Keşfet - Harita Görünümü Ekranı.
 * OpenStreetMap (osmdroid) ve GPS konum servisi ile mekanları haritada gösterir,
 * arama ve kategori filtrelemesi sunar.
 */
public class ExploreMapActivity extends AppCompatActivity {

    private static final int REQUEST_LOCATION_PERMISSION = 1001;

    private MapView mapView;
    private CardView cardSummary;
    private TextView tvPlaceTitle;
    private TextView tvPlaceCategory;
    private TextView tvPlaceAddress;
    private Button btnDetails;
    private EditText etSearch;
    private Button btnSaved;
    private FloatingActionButton fabAdd;

    private Place selectedPlace = null;
    private final List<Marker> markers = new ArrayList<>();
    private String currentCategoryFilter = "Tümü";
    private String searchQuery = "";
    private MyLocationNewOverlay locationOverlay = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().load(getApplicationContext(), getPreferences(MODE_PRIVATE));
        setContentView(R.layout.activity_explore_map);

        mapView = findViewById(R.id.mapView);
        cardSummary = findViewById(R.id.cardSummary);
        tvPlaceTitle = findViewById(R.id.tvPlaceTitle);
        tvPlaceCategory = findViewById(R.id.tvPlaceCategory);
        tvPlaceAddress = findViewById(R.id.tvPlaceAddress);
        btnDetails = findViewById(R.id.btnDetails);
        etSearch = findViewById(R.id.etSearch);
        btnSaved = findViewById(R.id.btnSaved);
        fabAdd = findViewById(R.id.fabAdd);

        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(15.0);
        GeoPoint startPoint = new GeoPoint(38.4556, 27.2281);
        mapView.getController().setCenter(startPoint);

        setupLocationOverlay();
        setupChips();
        setupSearch();
        loadMarkers();

        btnSaved.setOnClickListener(v -> startActivity(new Intent(ExploreMapActivity.this, SavedPlacesActivity.class)));

        fabAdd.setOnClickListener(v -> startActivity(new Intent(ExploreMapActivity.this, AddPlaceActivity.class)));

        btnDetails.setOnClickListener(v -> {
            if (selectedPlace != null) {
                Intent intent = new Intent(ExploreMapActivity.this, PlaceDetailActivity.class);
                intent.putExtra("PLACE_ID", selectedPlace.getId());
                startActivity(intent);
            }
        });
    }

    private void setupLocationOverlay() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation();
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    REQUEST_LOCATION_PERMISSION
            );
        }
    }

    private void enableMyLocation() {
        GpsMyLocationProvider provider = new GpsMyLocationProvider(this);
        locationOverlay = new MyLocationNewOverlay(provider, mapView);
        locationOverlay.enableMyLocation();
        locationOverlay.enableFollowLocation();
        mapView.getOverlays().add(locationOverlay);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_PERMISSION && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
        if (locationOverlay != null) {
            locationOverlay.enableMyLocation();
        }
        loadMarkers();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (locationOverlay != null) {
            locationOverlay.disableMyLocation();
        }
        mapView.onPause();
    }

    private void loadMarkers() {
        for (Marker m : markers) {
            mapView.getOverlays().remove(m);
        }
        markers.clear();

        List<Place> filtered = new ArrayList<>();
        for (Place place : MockRepository.places) {
            boolean matchesCategory = currentCategoryFilter.equals("Tümü") || place.getCategory().equalsIgnoreCase(currentCategoryFilter);
            boolean matchesSearch = place.getTitle().toLowerCase(Locale.ROOT).contains(searchQuery.toLowerCase(Locale.ROOT)) ||
                    place.getDescription().toLowerCase(Locale.ROOT).contains(searchQuery.toLowerCase(Locale.ROOT));
            if (matchesCategory && matchesSearch) {
                filtered.add(place);
            }
        }

        for (Place place : filtered) {
            Marker marker = new Marker(mapView);
            marker.setPosition(new GeoPoint(place.getLatitude(), place.getLongitude()));
            marker.setTitle(place.getTitle());
            marker.setSnippet(place.getCategory() + " - Puan: " + place.getRating());
            marker.setOnMarkerClickListener((m, mapView1) -> {
                selectedPlace = place;
                showSummaryCard(place);
                m.showInfoWindow();
                return true;
            });
            mapView.getOverlays().add(marker);
            markers.add(marker);
        }
        mapView.invalidate();
    }

    private void showSummaryCard(Place place) {
        cardSummary.setVisibility(View.VISIBLE);
        tvPlaceTitle.setText(place.getTitle());
        tvPlaceCategory.setText(String.format(Locale.US, "%s • ⭐ %.1f", place.getCategory(), place.getRating()));
        tvPlaceAddress.setText(place.getAddress());
    }

    private void setupChips() {
        findViewById(R.id.chipAll).setOnClickListener(v -> { currentCategoryFilter = "Tümü"; loadMarkers(); });
        findViewById(R.id.chipCafe).setOnClickListener(v -> { currentCategoryFilter = "Kafe"; loadMarkers(); });
        findViewById(R.id.chipStudy).setOnClickListener(v -> { currentCategoryFilter = "Çalışma Alanı"; loadMarkers(); });
        findViewById(R.id.chipConcert).setOnClickListener(v -> { currentCategoryFilter = "Konser"; loadMarkers(); });
        findViewById(R.id.chipExhibition).setOnClickListener(v -> { currentCategoryFilter = "Sergi"; loadMarkers(); });
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString();
                loadMarkers();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
}
