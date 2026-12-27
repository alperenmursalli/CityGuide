package com.example.cityguide.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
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

// favorites and the places this user added, nearest first
// long press on your own place deletes it
public class SavedPlacesActivity extends AppCompatActivity {

    private RecyclerView rvSaved;
    private TextView tvEmpty;
    private PlaceAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_places);
        InsetsHelper.padRoot(this);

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
            // only my favorites and the places i added, not other users places
            if (MockRepository.isFavorite(place) || MockRepository.isMine(place)) {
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

    // ask first, deleting by mistake would be bad
    private void askDelete(Place place) {
        if (!MockRepository.isMine(place)) {
            Toast.makeText(this, R.string.delete_only_own, Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, place.getTitle()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    MockRepository.deletePlace(place.getId());
                    Toast.makeText(this, R.string.place_deleted, Toast.LENGTH_SHORT).show();
                    loadSavedPlaces();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    // adapter is made once, after that only the list changes (like updateUI() in the book)
    private void showList(List<Place> saved) {
        if (adapter == null) {
            adapter = new PlaceAdapter(saved, place -> {
                Intent intent = new Intent(SavedPlacesActivity.this, PlaceDetailActivity.class);
                intent.putExtra("PLACE_ID", place.getId());
                startActivity(intent);
            }, this::askDelete);
            rvSaved.setAdapter(adapter);
        } else {
            adapter.setPlaces(saved);
            adapter.notifyDataSetChanged();
        }
    }
}
