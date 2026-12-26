package com.example.cityguide.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import com.example.cityguide.R;
import com.example.cityguide.data.MockRepository;
import com.example.cityguide.model.Place;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// add place screen, opens from the + button or a long press on the map
public class AddPlaceActivity extends AppCompatActivity {

    public static final String EXTRA_LAT = "EXTRA_LAT";
    public static final String EXTRA_LNG = "EXTRA_LNG";

    private static final int REQUEST_LOCATION_PERMISSION = 2001;

    private EditText etLat;
    private EditText etLng;
    private EditText etAddress;
    private ImageView ivPreview;
    private String savedPhotoPath = null;
    private FusedLocationProviderClient fusedLocationClient;

    // opens the gallery and gives back the picked image
    private final ActivityResultLauncher<String> photoPicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    savedPhotoPath = copyImageToInternal(uri);
                    if (savedPhotoPath != null) {
                        ivPreview.setVisibility(View.VISIBLE);
                        ivPreview.setImageURI(Uri.fromFile(new File(savedPhotoPath)));
                        Toast.makeText(this, R.string.photo_saved, Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_place);
        InsetsHelper.padRoot(this);

        EditText etTitle = findViewById(R.id.etTitle);
        EditText etCategory = findViewById(R.id.etCategory);
        EditText etDescription = findViewById(R.id.etDescription);
        etAddress = findViewById(R.id.etAddress);
        etLat = findViewById(R.id.etLat);
        etLng = findViewById(R.id.etLng);
        ivPreview = findViewById(R.id.ivPreview);
        Button btnSelectPhoto = findViewById(R.id.btnSelectPhoto);
        Button btnUseLocation = findViewById(R.id.btnUseLocation);
        Button btnSave = findViewById(R.id.btnSave);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        btnSelectPhoto.setOnClickListener(v -> photoPicker.launch("image/*"));

        // coming from a long press, fill the coordinates and find the address
        if (getIntent().hasExtra(EXTRA_LAT) && getIntent().hasExtra(EXTRA_LNG)) {
            double lat = getIntent().getDoubleExtra(EXTRA_LAT, 0);
            double lng = getIntent().getDoubleExtra(EXTRA_LNG, 0);
            etLat.setText(String.valueOf(lat));
            etLng.setText(String.valueOf(lng));
            reverseGeocode(lat, lng);
        }

        btnUseLocation.setOnClickListener(v -> useCurrentLocation());

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            if (category.isEmpty()) {
                category = "Cafe";
            }
            String description = etDescription.getText().toString().trim();
            String address = etAddress.getText().toString().trim();

            // campus is the default if the boxes are empty or wrong
            double lat = 38.4556;
            double lng = 27.2281;

            try {
                lat = Double.parseDouble(etLat.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            try {
                lng = Double.parseDouble(etLng.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            if (title.isEmpty() || address.isEmpty()) {
                Toast.makeText(AddPlaceActivity.this, "please enter place name and address", Toast.LENGTH_SHORT).show();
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
            newPlace.setImageUri(savedPhotoPath);

            MockRepository.addPlace(newPlace);
            Toast.makeText(AddPlaceActivity.this, "place added successfully!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    // copy the photo into the app folder, the gallery uri stops working later
    private String copyImageToInternal(Uri uri) {
        File outFile = new File(getFilesDir(), "place_" + System.currentTimeMillis() + ".jpg");
        try (InputStream in = getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(outFile)) {
            if (in == null) {
                return null;
            }
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return outFile.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    // ask for permission first, then get a fresh gps location
    private void useCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    REQUEST_LOCATION_PERMISSION);
            return;
        }
        Toast.makeText(this, R.string.getting_location, Toast.LENGTH_SHORT).show();
        try {
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, new CancellationTokenSource().getToken())
                    .addOnSuccessListener(this::applyLocation)
                    .addOnFailureListener(e ->
                            Toast.makeText(this, R.string.location_not_available, Toast.LENGTH_SHORT).show());
        } catch (SecurityException e) {
            Toast.makeText(this, R.string.location_permission_needed, Toast.LENGTH_SHORT).show();
        }
    }

    private void applyLocation(Location location) {
        if (location == null) {
            Toast.makeText(this, R.string.location_not_available, Toast.LENGTH_SHORT).show();
            return;
        }
        etLat.setText(String.valueOf(location.getLatitude()));
        etLng.setText(String.valueOf(location.getLongitude()));
        reverseGeocode(location.getLatitude(), location.getLongitude());
    }

    // coordinates to address with Geocoder, in a new thread because it can be slow
    // only fills the address box if it is still empty
    private void reverseGeocode(double lat, double lng) {
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            String addressLine = null;
            try {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    addressLine = addresses.get(0).getAddressLine(0);
                }
            } catch (Exception ignored) {
            }
            final String finalAddress = addressLine;
            main.post(() -> {
                if (finalAddress != null && etAddress.getText().toString().trim().isEmpty()) {
                    etAddress.setText(finalAddress);
                }
            });
        }).start();
    }

    // if allowed try the location again
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_PERMISSION && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            useCurrentLocation();
        } else if (requestCode == REQUEST_LOCATION_PERMISSION) {
            Toast.makeText(this, R.string.location_permission_needed, Toast.LENGTH_SHORT).show();
        }
    }
}
