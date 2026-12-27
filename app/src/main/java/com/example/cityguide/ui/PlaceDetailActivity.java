package com.example.cityguide.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cityguide.R;
import com.example.cityguide.adapter.ReviewAdapter;
import com.example.cityguide.data.MockRepository;
import com.example.cityguide.model.Place;
import com.example.cityguide.model.Review;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// detail screen of one place, the id comes with the PLACE_ID extra
public class PlaceDetailActivity extends AppCompatActivity {

    private Place place;
    private TextView tvCategoryRating;
    private Button btnFavorite;
    private RecyclerView rvReviews;
    private ReviewAdapter reviewAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);
        InsetsHelper.padRoot(this);

        String placeId = getIntent().getStringExtra("PLACE_ID");
        Place found = null;
        for (Place p : MockRepository.places) {
            if (p.getId().equals(placeId)) {
                found = p;
                break;
            }
        }

        if (found == null) {
            Toast.makeText(this, "place not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        place = found;

        ImageView ivPhoto = findViewById(R.id.ivPhoto);
        TextView tvTitle = findViewById(R.id.tvTitle);
        tvCategoryRating = findViewById(R.id.tvCategoryRating);
        TextView tvAddress = findViewById(R.id.tvAddress);
        TextView tvHours = findViewById(R.id.tvHours);
        TextView tvDescription = findViewById(R.id.tvDescription);
        Button btnDirections = findViewById(R.id.btnDirections);
        Button btnShare = findViewById(R.id.btnShare);
        btnFavorite = findViewById(R.id.btnFavorite);
        rvReviews = findViewById(R.id.rvReviews);
        RatingBar ratingBar = findViewById(R.id.ratingBar);
        EditText etComment = findViewById(R.id.etComment);
        Button btnAddReview = findViewById(R.id.btnAddReview);

        if (place.getImageUri() != null && !place.getImageUri().isEmpty()) {
            ivPhoto.setImageURI(Uri.fromFile(new File(place.getImageUri())));
        } else {
            ivPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        tvTitle.setText(place.getTitle());
        tvCategoryRating.setText(String.format(Locale.US, "%s • ⭐ %.1f", place.getCategory(), place.getRating()));
        tvAddress.setText(String.format("Address: %s", place.getAddress()));
        tvHours.setText(String.format("Working Hours: %s", place.getWorkingHours()));
        tvDescription.setText(place.getDescription());

        updateFavoriteButton();

        // favorite on or off, the repository also saves it
        btnFavorite.setOnClickListener(v -> {
            MockRepository.toggleFavorite(place.getId());
            updateFavoriteButton();
            Toast.makeText(PlaceDetailActivity.this, MockRepository.isFavorite(place) ? "added to favorites" : "removed from favorites", Toast.LENGTH_SHORT).show();
        });

        // implicit intent with a geo: uri, google maps app or the browser if it is not installed
        // resolveActivity works on android 11+ because of <queries> in the manifest
        btnDirections.setOnClickListener(v -> {
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + place.getLatitude() + "," + place.getLongitude() + "(" + Uri.encode(place.getTitle()) + ")");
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

        // implicit intent ACTION_SEND, the chooser shows apps like whatsapp or mail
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
        // the adapter gets the same list as the place
        reviewAdapter = new ReviewAdapter(place.getReviews());
        rvReviews.setAdapter(reviewAdapter);
        updateRatingText();

        btnAddReview.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String comment = etComment.getText().toString().trim();

            // at least 1 star and a comment
            if (rating < 1.0f) {
                Toast.makeText(PlaceDetailActivity.this, "please select at least 1 star", Toast.LENGTH_SHORT).show();
                return;
            }
            if (comment.isEmpty()) {
                Toast.makeText(PlaceDetailActivity.this, "please write a comment", Toast.LENGTH_SHORT).show();
                return;
            }

            String username = (MockRepository.currentUser != null) ? MockRepository.currentUser.getUsername() : "Guest";
            // review with the logged in username and todays date
            Review newReview = new Review(
                    String.valueOf(System.currentTimeMillis()),
                    place.getId(),
                    username,
                    rating,
                    comment,
                    new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date())
            );
            MockRepository.addReview(place.getId(), newReview);
            ratingBar.setRating(5.0f);
            etComment.setText("");
            // only the new row is added
            reviewAdapter.notifyItemInserted(place.getReviews().size() - 1);
            updateRatingText();
            Toast.makeText(PlaceDetailActivity.this, "review added", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateFavoriteButton() {
        btnFavorite.setText(MockRepository.isFavorite(place) ? "Remove from Favorites" : "Add to Favorites");
    }

    private void updateRatingText() {
        tvCategoryRating.setText(String.format(Locale.US, "%s • ⭐ %.1f", place.getCategory(), place.getRating()));
    }
}
