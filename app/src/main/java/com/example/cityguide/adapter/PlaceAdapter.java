package com.example.cityguide.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cityguide.R;
import com.example.cityguide.data.MockRepository;
import com.example.cityguide.model.Place;

import java.util.List;
import java.util.Locale;

// recyclerview adapter for the saved places list, one row is item_place.xml
public class PlaceAdapter extends RecyclerView.Adapter<PlaceAdapter.ViewHolder> {

    public interface OnPlaceClickListener {
        void onPlaceClick(Place place);
    }

    // long press, the saved screen uses it for deleting
    public interface OnPlaceLongClickListener {
        void onPlaceLongClick(Place place);
    }

    private List<Place> places;
    private final OnPlaceClickListener listener;
    private final OnPlaceLongClickListener longListener;

    public PlaceAdapter(List<Place> places, OnPlaceClickListener listener, OnPlaceLongClickListener longListener) {
        this.places = places;
        this.listener = listener;
        this.longListener = longListener;
    }

    // activity gives the new list and then calls notifyDataSetChanged()
    public void setPlaces(List<Place> places) {
        this.places = places;
    }

    // keeps the views of one row so findViewById runs only once
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvCategoryRating;
        TextView tvAddress;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategoryRating = itemView.findViewById(R.id.tvCategoryRating);
            tvAddress = itemView.findViewById(R.id.tvAddress);
        }
    }

    // new row from item_place.xml
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_place, parent, false);
        return new ViewHolder(view);
    }

    // fill the row with the place at this position
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Place place = places.get(position);
        holder.tvTitle.setText(place.getTitle());
        // Locale.US so the number has a dot not a comma
        String info = String.format(Locale.US, "%s • ⭐ %.1f", place.getCategory(), place.getRating());
        // so the user sees which ones can be deleted
        if (MockRepository.isMine(place)) {
            info += " • " + holder.itemView.getContext().getString(R.string.added_by_you);
        }
        holder.tvCategoryRating.setText(info);
        holder.tvAddress.setText(place.getAddress());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPlaceClick(place);
            }
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (longListener != null) {
                longListener.onPlaceLongClick(place);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return places.size();
    }
}
