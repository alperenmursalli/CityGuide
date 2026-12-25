package com.example.cityguide.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cityguide.R;
import com.example.cityguide.data.MockRepository;
import com.example.cityguide.model.Place;

import java.util.ArrayList;

/**
 * Add New Place and Event Screen.
 * Enables users to define new locations or events on the map.
 */
public class AddPlaceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_place);

        EditText etTitle = findViewById(R.id.etTitle);
        EditText etCategory = findViewById(R.id.etCategory);
        EditText etDescription = findViewById(R.id.etDescription);
        EditText etAddress = findViewById(R.id.etAddress);
        EditText etLat = findViewById(R.id.etLat);
        EditText etLng = findViewById(R.id.etLng);
        Button btnUseLocation = findViewById(R.id.btnUseLocation);
        Button btnSave = findViewById(R.id.btnSave);

        btnUseLocation.setOnClickListener(v -> {
            etLat.setText("38.4556");
            etLng.setText("27.2281");
            etAddress.setText("Ege University Campus, Bornova/Izmir");
            Toast.makeText(AddPlaceActivity.this, "Current location applied", Toast.LENGTH_SHORT).show();
        });

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            if (category.isEmpty()) {
                category = "Cafe";
            }
            String description = etDescription.getText().toString().trim();
            String address = etAddress.getText().toString().trim();

            double lat = 38.4556;
            double lng = 27.2281;

            try {
                lat = Double.parseDouble(etLat.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            try {
                lng = Double.parseDouble(etLng.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            if (title.isEmpty() || address.isEmpty()) {
                Toast.makeText(AddPlaceActivity.this, "Please enter place title and address", Toast.LENGTH_SHORT).show();
                return;
            }

            String addedBy = (MockRepository.currentUser != null) ? MockRepository.currentUser.getUsername() : "User";
            Place newPlace = new Place(
                    String.valueOf(System.currentTimeMillis()),
                    title,
                    category,
                    lat,
                    lng,
                    address,
                    "09:00 - 21:00",
                    5.0f,
                    android.R.drawable.ic_menu_gallery,
                    description.isEmpty() ? "New place added by user." : description,
                    new ArrayList<>(),
                    false,
                    addedBy
            );

            MockRepository.addPlace(newPlace);
            Toast.makeText(AddPlaceActivity.this, "Place added successfully!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
