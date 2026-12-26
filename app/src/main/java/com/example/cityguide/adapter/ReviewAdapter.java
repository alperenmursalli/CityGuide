package com.example.cityguide.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cityguide.R;
import com.example.cityguide.model.Review;

import java.util.List;
import java.util.Locale;

// adapter for the reviews on the detail screen, one row is item_review.xml
// it uses the same list as the place so a new review only needs notifyItemInserted()
public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ViewHolder> {

    private final List<Review> reviews;

    public ReviewAdapter(List<Review> reviews) {
        this.reviews = reviews;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvReviewHeader;
        TextView tvComment;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvReviewHeader = itemView.findViewById(R.id.tvReviewHeader);
            tvComment = itemView.findViewById(R.id.tvComment);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Review review = reviews.get(position);
        holder.tvReviewHeader.setText(String.format(Locale.US, "%s • ⭐ %.1f (%s)", review.getUsername(), review.getRating(), review.getDate()));
        holder.tvComment.setText(review.getComment());
    }

    @Override
    public int getItemCount() {
        return reviews.size();
    }
}
