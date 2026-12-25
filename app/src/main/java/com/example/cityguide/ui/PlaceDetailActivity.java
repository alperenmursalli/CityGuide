package com.example.cityguide.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cityguide.R;
import com.example.cityguide.adapter.ReviewAdapter;
import com.example.cityguide.data.MockRepository;
import com.example.cityguide.model.Place;
import com.example.cityguide.model.Review;

import java.util.Locale;

/**
 * Place / Event Detail Screen.
 * Displays average rating, address, working hours, implicit intent map navigation & sharing,
 * and review submission capabilities.
 */
public class PlaceDetailActivity extends AppCompatActivity {

    private Place place;
    private TextView tvCategoryRating;
    private Button btnFavorite;
    private RecyclerView rvReviews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);

        String placeId = getIntent().getStringExtra("PLACE_ID");
        Place found = null;
        for (Place p : MockRepository.places) {
            if (p.getId().equals(placeId)) {
                found = p;
                break;
            }
        }

        if (found == null) {
            Toast.makeText(this, "Place not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        place = found;

        TextView tvTitle = findViewById(R.id.tvTitle);
        tvCategoryRating = findViewById(R.id.tvCategoryRating);
        TextView tvAddress = findViewById(R.id.tvAddress);
        TextView tvHours = findViewById(R.id.tvHours);
        TextView tvDescription = findViewById(R.id.tvDescription);
        Button btnDirections = findViewById(R.id.btnDirections);
        Button btnShare = findViewById(R.id.btnShare);
        btnFavorite = findViewById(R.id.btnFavorite);
        rvReviews = findViewById(R.id.rvReviews);
        EditText etRating = findViewById(R.id.etRating);
        EditText etComment = findViewById(R.id.etComment);
        Button btnAddReview = findViewById(R.id.btnAddReview);

        tvTitle.setText(place.getTitle());
        tvCategoryRating.setText(String.format(Locale.US, "%s • ⭐ %.1f", place.getCategory(), place.getRating()));
        tvAddress.setText(String.format("Address: %s", place.getAddress()));
        tvHours.setText(String.format("Working Hours: %s", place.getWorkingHours()));
        tvDescription.setText(place.getDescription());

        updateFavoriteButton();

        btnFavorite.setOnClickListener(v -> {
            MockRepository.toggleFavorite(place.getId());
            updateFavoriteButton();
            Toast.makeText(PlaceDetailActivity.this, place.isFavorite() ? "Added to favorites" : "Removed from favorites", Toast.LENGTH_SHORT).show();
        });

        // Implicit Intent: Get Directions (Google Maps)
        btnDirections.setOnClickListener(v -> {
            Uri gmmIntentUri = Uri.parse("geo:" + place.getLatitude() + "," + place.getLongitude() + "?q=" + Uri.encode(place.getTitle()));
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            try {
                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + place.getLatitude() + "," + place.getLongitude()));
                    startActivity(browserIntent);
                }
            } catch (ActivityNotFoundException e) {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + place.getLatitude() + "," + place.getLongitude()));
                startActivity(browserIntent);
            }
        });

        // Implicit Intent: Data Sharing (ACTION_SEND)
        btnShare.setOnClickListener(v -> {
            String shareText = "City Guide Recommendation:\n*" + place.getTitle() + "*\n" + place.getDescription() + "\nAddress: " + place.getAddress() + "\nRating: ⭐ " + place.getRating();
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            sendIntent.setType("text/plain");
            Intent shareIntent = Intent.createChooser(sendIntent, "Share Place");
            startActivity(shareIntent);
        });

        rvReviews.setLayoutManager(new LinearLayoutManager(this));
        loadReviews();

        btnAddReview.setOnClickListener(v -> {
            String ratingStr = etRating.getText().toString().trim();
            String comment = etComment.getText().toString().trim();

            float rating;
            try {
                rating = Float.parseFloat(ratingStr);
            } catch (NumberFormatException e) {
                rating = 5.0f;
            }

            if (rating < 1.0f || rating > 5.0f) {
                Toast.makeText(PlaceDetailActivity.this, "Rating must be between 1 and 5", Toast.LENGTH_SHORT).show();
                return;
            }
            if (comment.isEmpty()) {
                Toast.makeText(PlaceDetailActivity.this, "Please enter a comment", Toast.LENGTH_SHORT).show();
                return;
            }

            String username = (MockRepository.currentUser != null) ? MockRepository.currentUser.getUsername() : "Guest";
            Review newReview = new Review(
                    String.valueOf(System.currentTimeMillis()),
                    place.getId(),
                    username,
                    rating,
                    comment,
                    "Today"
            );
            MockRepository.addReview(place.getId(), newReview);
            etRating.setText("");
            etComment.setText("");
            loadReviews();
            Toast.makeText(PlaceDetailActivity.this, "Your review has been added", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateFavoriteButton() {
        btnFavorite.setText(place.isFavorite() ? "Remove from Favorites" : "Add to Favorites");
    }

    private void loadReviews() {
        rvReviews.setAdapter(new ReviewAdapter(place.getReviews()));
        tvCategoryRating.setText(String.format(Locale.US, "%s • ⭐ %.1f", place.getCategory(), place.getRating()));
    }
}
