package com.example.cityguide.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cityguide.R;
import com.example.cityguide.adapter.PlaceAdapter;
import com.example.cityguide.data.MockRepository;
import com.example.cityguide.model.Place;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// list of the favorite places and the places users added, nearest first
public class SavedPlacesActivity extends AppCompatActivity {

    private RecyclerView rvSaved;
    private TextView tvEmpty;
    private PlaceAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_places);

        rvSaved = findViewById(R.id.rvSaved);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvSaved.setLayoutManager(new LinearLayoutManager(this));
    }

    // loaded in onResume so changes from the detail screen show up
    @Override
    protected void onResume() {
        super.onResume();
        loadSavedPlaces();
    }

    private void loadSavedPlaces() {
        List<Place> saved = new ArrayList<>();
        for (Place place : MockRepository.places) {
            // favorites and places not added by Admin
            if (place.isFavorite() || !place.getAddedBy().equalsIgnoreCase("Admin")) {
                saved.add(place);
            }
        }

        if (saved.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvSaved.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvSaved.setVisibility(View.VISIBLE);
            sortByDistanceThenShow(saved);
        }
    }

    // sort by distance with the last known location, without permission just show the list
    private void sortByDistanceThenShow(List<Place> saved) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            showList(saved);
            return;
        }
        try {
            FusedLocationProviderClient client = LocationServices.getFusedLocationProviderClient(this);
            client.getLastLocation()
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            sortByDistance(saved, location);
                        }
                        showList(saved);
                    })
                    .addOnFailureListener(e -> showList(saved));
        } catch (SecurityException e) {
            showList(saved);
        }
    }

    private void sortByDistance(List<Place> saved, Location location) {
        Collections.sort(saved, Comparator.comparingDouble(p -> {
            float[] results = new float[1];
            Location.distanceBetween(location.getLatitude(), location.getLongitude(),
                    p.getLatitude(), p.getLongitude(), results);
            return results[0];
        }));
    }

    // adapter is made once, after that only the list changes (like updateUI() in the book)
    private void showList(List<Place> saved) {
        if (adapter == null) {
            adapter = new PlaceAdapter(saved, place -> {
                Intent intent = new Intent(SavedPlacesActivity.this, PlaceDetailActivity.class);
                intent.putExtra("PLACE_ID", place.getId());
                startActivity(intent);
            });
            rvSaved.setAdapter(adapter);
        } else {
            adapter.setPlaces(saved);
            adapter.notifyDataSetChanged();
        }
    }
}
