package com.example.watchlist.ui.watchlist

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.watchlist.R
import com.example.watchlist.api.RetrofitClient
import com.example.watchlist.data.Movie
import com.example.watchlist.databinding.ItemMovieWatchlistBinding

class WatchlistAdapter(
    private val onMovieClick: (Movie) -> Unit,
    private val onRemoveClick: (Movie) -> Unit,
    private val onRateClick: (Movie) -> Unit
) : ListAdapter<Movie, WatchlistAdapter.WatchlistViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WatchlistViewHolder {
        val binding = ItemMovieWatchlistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WatchlistViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WatchlistViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class WatchlistViewHolder(private val binding: ItemMovieWatchlistBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(movie: Movie) {
            binding.textTitle.text = movie.title
            binding.textYear.text = movie.releaseDate?.take(4) ?: "—"
            binding.textStatus.text = if (movie.isWatched) "Obejrzany" else "Do obejrzenia"
            if (movie.isWatched && movie.userRating > 0f) {
                binding.textUserRating.visibility = View.VISIBLE
                binding.textUserRating.text = "Twoja ocena: ${movie.userRating}/10"
            } else {
                binding.textUserRating.visibility = View.GONE
            }
            Glide.with(binding.root.context)
                .load(movie.posterPath?.let { RetrofitClient.IMAGE_BASE_URL + it })
                .placeholder(R.drawable.ic_movie_placeholder)
                .error(R.drawable.ic_movie_placeholder)
                .into(binding.imagePoster)
            binding.root.setOnClickListener { onMovieClick(movie) }
            binding.buttonRemove.setOnClickListener { onRemoveClick(movie) }
            binding.buttonRate.setOnClickListener { onRateClick(movie) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Movie>() {
        override fun areItemsTheSame(oldItem: Movie, newItem: Movie) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Movie, newItem: Movie) = oldItem == newItem
    }
}
