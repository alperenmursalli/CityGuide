package com.example.cityguide.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cityguide.R
import com.example.cityguide.model.Review

/**
 * Mekana ait kullanıcı yorumlarını RecyclerView üzerinde listelemek için adapter sınıfı.
 */
class ReviewAdapter(private val reviews: List<Review>) : RecyclerView.Adapter<ReviewAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvReviewHeader: TextView = view.findViewById(R.id.tvReviewHeader)
        val tvComment: TextView = view.findViewById(R.id.tvComment)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_review, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val review = reviews[position]
        holder.tvReviewHeader.text = "${review.username} • ⭐ ${review.rating} (${review.date})"
        holder.tvComment.text = review.comment
    }

    override fun getItemCount() = reviews.size
}
