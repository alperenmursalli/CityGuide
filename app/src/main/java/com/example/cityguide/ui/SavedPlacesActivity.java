package com.example.cityguide.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cityguide.R;
import com.example.cityguide.adapter.PlaceAdapter;
import com.example.cityguide.data.MockRepository;
import com.example.cityguide.model.Place;

import java.util.ArrayList;
import java.util.List;

/**
 * Favori ve Eklenen Mekanlar Ekranı.
 * Kullanıcının favorilediği ve sisteme eklediği mekanları listeler.
 */
public class SavedPlacesActivity extends AppCompatActivity {

    private RecyclerView rvSaved;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_places);

        rvSaved = findViewById(R.id.rvSaved);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvSaved.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSavedPlaces();
    }

    private void loadSavedPlaces() {
        List<Place> saved = new ArrayList<>();
        for (Place place : MockRepository.places) {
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
            rvSaved.setAdapter(new PlaceAdapter(saved, place -> {
                Intent intent = new Intent(SavedPlacesActivity.this, PlaceDetailActivity.class);
                intent.putExtra("PLACE_ID", place.getId());
                startActivity(intent);
            }));
        }
    }
}
