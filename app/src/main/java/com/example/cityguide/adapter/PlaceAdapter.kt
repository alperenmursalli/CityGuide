package com.example.cityguide.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cityguide.R
import com.example.cityguide.model.Place
import java.util.Locale

/**
 * Kaydedilen mekanları RecyclerView üzerinde listelemek için adapter sınıfı.
 */
class PlaceAdapter(
    private val places: List<Place>,
    private val onClick: (Place) -> Unit
) : RecyclerView.Adapter<PlaceAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvCategoryRating: TextView = view.findViewById(R.id.tvCategoryRating)
        val tvAddress: TextView = view.findViewById(R.id.tvAddress)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_place, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val place = places[position]
        holder.tvTitle.text = place.title
        holder.tvCategoryRating.text = "${place.category} • ⭐ ${String.format(Locale.US, "%.1f", place.rating)}"
        holder.tvAddress.text = place.address
        holder.itemView.setOnClickListener { onClick(place) }
    }

    override fun getItemCount() = places.size
}
