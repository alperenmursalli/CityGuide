package com.example.cityguide.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.cityguide.BuildConfig;
import com.example.cityguide.R;
import com.example.cityguide.data.GeoSearch;
import com.example.cityguide.data.MockRepository;
import com.example.cityguide.model.Place;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase;
import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// main map screen
public class ExploreMapActivity extends AppCompatActivity {

    private static final int REQUEST_LOCATION_PERMISSION = 1001;

    // maptiler map tiles, key is read from local.properties via BuildConfig
    private static final OnlineTileSourceBase MAPTILER = new XYTileSource(
            "MapTiler_Streets",
            0, 20, 256, ".png?key=" + BuildConfig.MAPTILER_API_KEY,
            new String[]{
                    "https://api.maptiler.com/maps/streets-v2/256/"
            }
    );

    private MapView mapView;
    private CardView cardSummary;
    private TextView tvPlaceTitle;
    private TextView tvPlaceCategory;
    private TextView tvPlaceAddress;
    private TextView tvPlaceDistance;
    private EditText etSearch;

    private Place selectedPlace = null;
    private final List<Marker> markers = new ArrayList<>();
    private Marker searchMarker = null;
    private String currentCategoryFilter = "All";
    private String searchQuery = "";
    private MyLocationNewOverlay locationOverlay = null;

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
        tvPlaceDistance = findViewById(R.id.tvPlaceDistance);
        etSearch = findViewById(R.id.etSearch);
        Button btnDetails = findViewById(R.id.btnDetails);
        Button btnDirectionsCard = findViewById(R.id.btnDirectionsCard);
        Button btnSaved = findViewById(R.id.btnSaved);
        ImageButton btnLogout = findViewById(R.id.btnLogout);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        FloatingActionButton fabLocation = findViewById(R.id.fabLocation);

        // setup map center and zoom
        mapView.setTileSource(MAPTILER);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(15.0);
        GeoPoint startPoint = new GeoPoint(38.4556, 27.2281);
        mapView.getController().setCenter(startPoint);

        setupLocationOverlay();
        setupLongPressToAdd();
        setupChips();
        setupSearch();
        loadMarkers();

        Toast.makeText(this, R.string.long_press_hint, Toast.LENGTH_SHORT).show();

        btnSaved.setOnClickListener(v -> startActivity(new Intent(ExploreMapActivity.this, SavedPlacesActivity.class)));

        fabAdd.setOnClickListener(v -> startActivity(new Intent(ExploreMapActivity.this, AddPlaceActivity.class)));

        fabLocation.setOnClickListener(v -> goToMyLocation());

        btnLogout.setOnClickListener(v -> {
            MockRepository.logout();
            Intent intent = new Intent(ExploreMapActivity.this, AuthActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnDirectionsCard.setOnClickListener(v -> {
            if (selectedPlace != null) {
                openDirections(selectedPlace);
            }
        });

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

    // long-press anywhere on the map to add a place at that exact spot
    private void setupLongPressToAdd() {
        MapEventsReceiver receiver = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                return false;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                Intent intent = new Intent(ExploreMapActivity.this, AddPlaceActivity.class);
                intent.putExtra(AddPlaceActivity.EXTRA_LAT, p.getLatitude());
                intent.putExtra(AddPlaceActivity.EXTRA_LNG, p.getLongitude());
                startActivity(intent);
                return true;
            }
        };
        // index 0 so markers stay on top and still receive their own taps
        mapView.getOverlays().add(0, new MapEventsOverlay(receiver));
    }

    // center the camera on the user's current location (blue dot)
    private void goToMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            setupLocationOverlay(); // triggers the permission request
            return;
        }
        if (locationOverlay == null) {
            enableMyLocation();
        }
        GeoPoint myLocation = locationOverlay != null ? locationOverlay.getMyLocation() : null;
        if (myLocation != null) {
            mapView.getController().animateTo(myLocation);
            mapView.getController().setZoom(16.0);
        } else {
            // GPS fix not ready yet; follow location so the map snaps as soon as a fix arrives
            if (locationOverlay != null) {
                locationOverlay.enableFollowLocation();
            }
            Toast.makeText(this, R.string.location_not_available, Toast.LENGTH_SHORT).show();
        }
    }

    // fire an implicit intent to navigate to the place (Google Maps, or browser fallback)
    private void openDirections(Place place) {
        Uri gmmIntentUri = Uri.parse("geo:" + place.getLatitude() + "," + place.getLongitude()
                + "?q=" + Uri.encode(place.getTitle()));
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        try {
            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
                return;
            }
        } catch (ActivityNotFoundException ignored) {
        }
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(
                "https://www.google.com/maps/search/?api=1&query="
                        + place.getLatitude() + "," + place.getLongitude())));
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
            marker.setIcon(pinForCategory(place.getCategory()));
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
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

    // give each category its own colored pin
    private Drawable pinForCategory(String category) {
        int color;
        if (category.equalsIgnoreCase("Cafe")) {
            color = ContextCompat.getColor(this, R.color.pin_cafe);
        } else if (category.equalsIgnoreCase("Study Area")) {
            color = ContextCompat.getColor(this, R.color.pin_study);
        } else if (category.equalsIgnoreCase("Concert")) {
            color = ContextCompat.getColor(this, R.color.pin_concert);
        } else if (category.equalsIgnoreCase("Exhibition")) {
            color = ContextCompat.getColor(this, R.color.pin_exhibition);
        } else {
            color = ContextCompat.getColor(this, R.color.pin_default);
        }
        Drawable pin = ContextCompat.getDrawable(this, R.drawable.ic_map_pin).mutate();
        pin.setTint(color);
        return pin;
    }

    // show summary card
    private void showSummaryCard(Place place) {
        cardSummary.setVisibility(View.VISIBLE);
        tvPlaceTitle.setText(place.getTitle());
        tvPlaceCategory.setText(String.format(Locale.US, "%s • ⭐ %.1f", place.getCategory(), place.getRating()));
        tvPlaceAddress.setText(place.getAddress());
        showDistance(place);
    }

    // compute and display how far the selected place is from the user
    private void showDistance(Place place) {
        GeoPoint myLocation = locationOverlay != null ? locationOverlay.getMyLocation() : null;
        if (myLocation == null) {
            tvPlaceDistance.setVisibility(View.GONE);
            return;
        }
        float[] results = new float[1];
        Location.distanceBetween(
                myLocation.getLatitude(), myLocation.getLongitude(),
                place.getLatitude(), place.getLongitude(),
                results);
        float meters = results[0];
        String text = meters >= 1000
                ? getString(R.string.distance_km, meters / 1000f)
                : getString(R.string.distance_m, (int) meters);
        tvPlaceDistance.setText(text);
        tvPlaceDistance.setVisibility(View.VISIBLE);
    }

    private void setupChips() {
        findViewById(R.id.chipAll).setOnClickListener(v -> { currentCategoryFilter = "All"; loadMarkers(); });
        findViewById(R.id.chipCafe).setOnClickListener(v -> { currentCategoryFilter = "Cafe"; loadMarkers(); });
        findViewById(R.id.chipStudy).setOnClickListener(v -> { currentCategoryFilter = "Study Area"; loadMarkers(); });
        findViewById(R.id.chipConcert).setOnClickListener(v -> { currentCategoryFilter = "Concert"; loadMarkers(); });
        findViewById(R.id.chipExhibition).setOnClickListener(v -> { currentCategoryFilter = "Exhibition"; loadMarkers(); });
    }

    private void setupSearch() {
        // live filtering of the local places as the user types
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

        // pressing the keyboard "search" key does an address/place lookup (geocoding)
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                geocodeSearch(etSearch.getText().toString().trim());
                return true;
            }
            return false;
        });
    }

    // look up a free-text query and move the map there, dropping a temporary marker
    private void geocodeSearch(String query) {
        if (query.isEmpty()) {
            return;
        }
        hideKeyboard();
        Toast.makeText(this, R.string.searching, Toast.LENGTH_SHORT).show();
        GeoSearch.search(query, result -> {
            if (result == null) {
                Toast.makeText(ExploreMapActivity.this, R.string.place_not_found, Toast.LENGTH_SHORT).show();
                return;
            }
            GeoPoint point = new GeoPoint(result.latitude, result.longitude);
            if (searchMarker != null) {
                mapView.getOverlays().remove(searchMarker);
            }
            searchMarker = new Marker(mapView);
            searchMarker.setPosition(point);
            searchMarker.setTitle(result.label);
            searchMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            mapView.getOverlays().add(searchMarker);
            searchMarker.showInfoWindow();
            mapView.getController().animateTo(point);
            mapView.getController().setZoom(16.0);
            mapView.invalidate();
        });
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }
}
