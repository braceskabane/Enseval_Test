package com.dicoding.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dicoding.celerates.databinding.ItemFavoriteBinding
import com.dicoding.core.domain.model.FavoriteQuote
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FavoriteAdapter(
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<FavoriteAdapter.ViewHolder>() {

    private var favorites: List<FavoriteQuote> = emptyList()

    class ViewHolder(
        private val binding: ItemFavoriteBinding,
        private val onDeleteClick: (Int) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(favorite: FavoriteQuote) {
            binding.tvFavQuote.text = "\"${favorite.body}\""
            binding.tvFavAuthor.text = "- ${favorite.author}"
            binding.tvFavTimestamp.text = getRelativeTime(favorite.timestampSaved)

            binding.btnDelete.setOnClickListener {
                onDeleteClick(favorite.id)
            }
        }

        private fun getRelativeTime(timestamp: Long): String {
            val diff = System.currentTimeMillis() - timestamp
            return when {
                diff < 60000 -> "Saved Just now"
                diff < 3600000 -> "Saved ${diff / 60000} minutes ago"
                diff < 86400000 -> "Saved ${diff / 3600000} hours ago"
                else -> SimpleDateFormat("Saved dd MMM yyyy", Locale.getDefault()).format(
                    Date(
                        timestamp
                    )
                )
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFavoriteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding, onDeleteClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(favorites[position])
    }

    override fun getItemCount(): Int = favorites.size

    fun submitList(newList: List<FavoriteQuote>) {
        favorites = newList
        notifyDataSetChanged()
    }
}