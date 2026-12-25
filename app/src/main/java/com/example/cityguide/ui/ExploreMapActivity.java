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
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase;
import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// main map screen
public class ExploreMapActivity extends AppCompatActivity {

    private static final int REQUEST_LOCATION_PERMISSION = 1001;

    private MapView mapView;
    private CardView cardSummary;
    private TextView tvPlaceTitle;
    private TextView tvPlaceCategory;
    private TextView tvPlaceAddress;
    private EditText etSearch;

    private Place selectedPlace = null;
    private final List<Marker> markers = new ArrayList<>();
    private String currentCategoryFilter = "All";
    private String searchQuery = "";
    private MyLocationNewOverlay locationOverlay = null;

    // openstreetmap tile source
    public static final OnlineTileSourceBase OSM_HTTPS = new XYTileSource(
            "CityGuide_OSM_v3",
            0, 19, 256, ".png",
            new String[]{
                    "https://tile.openstreetmap.org/"
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // osmdroid config
        Configuration.getInstance().setUserAgentValue("CityGuide/1.0 (Android)");
        Configuration.getInstance().load(getApplicationContext(), getSharedPreferences("osmdroid", MODE_PRIVATE));

        setContentView(R.layout.activity_explore_map);

        mapView = findViewById(R.id.mapView);
        cardSummary = findViewById(R.id.cardSummary);
        tvPlaceTitle = findViewById(R.id.tvPlaceTitle);
        tvPlaceCategory = findViewById(R.id.tvPlaceCategory);
        tvPlaceAddress = findViewById(R.id.tvPlaceAddress);
        Button btnDetails = findViewById(R.id.btnDetails);
        etSearch = findViewById(R.id.etSearch);
        Button btnSaved = findViewById(R.id.btnSaved);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        // setup map center and zoom
        mapView.setTileSource(OSM_HTTPS);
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

    // setup location overlay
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

    // load markers on map
    private void loadMarkers() {
        for (Marker m : markers) {
            mapView.getOverlays().remove(m);
        }
        markers.clear();

        List<Place> filtered = new ArrayList<>();
        for (Place place : MockRepository.places) {
            boolean matchesCategory = currentCategoryFilter.equalsIgnoreCase("All") ||
                    currentCategoryFilter.equalsIgnoreCase("Tümü") ||
                    place.getCategory().equalsIgnoreCase(currentCategoryFilter);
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
            marker.setSnippet(place.getCategory() + " - Rating: " + place.getRating());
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

    // show summary card
    private void showSummaryCard(Place place) {
        cardSummary.setVisibility(View.VISIBLE);
        tvPlaceTitle.setText(place.getTitle());
        tvPlaceCategory.setText(String.format(Locale.US, "%s • ⭐ %.1f", place.getCategory(), place.getRating()));
        tvPlaceAddress.setText(place.getAddress());
    }

    // setup chips
    private void setupChips() {
        findViewById(R.id.chipAll).setOnClickListener(v -> { currentCategoryFilter = "All"; loadMarkers(); });
        findViewById(R.id.chipCafe).setOnClickListener(v -> { currentCategoryFilter = "Cafe"; loadMarkers(); });
        findViewById(R.id.chipStudy).setOnClickListener(v -> { currentCategoryFilter = "Study Area"; loadMarkers(); });
        findViewById(R.id.chipConcert).setOnClickListener(v -> { currentCategoryFilter = "Concert"; loadMarkers(); });
        findViewById(R.id.chipExhibition).setOnClickListener(v -> { currentCategoryFilter = "Exhibition"; loadMarkers(); });
    }

    // setup search bar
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
