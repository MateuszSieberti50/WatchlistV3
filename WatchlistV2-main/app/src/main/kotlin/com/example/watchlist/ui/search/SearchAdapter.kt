package com.example.watchlist.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.watchlist.R
import com.example.watchlist.api.MovieResult
import com.example.watchlist.api.RetrofitClient
import com.example.watchlist.databinding.ItemMovieSearchBinding

class SearchAdapter(
    private val onMovieClick: (MovieResult) -> Unit,
    private val onAddClick: (MovieResult) -> Unit
) : ListAdapter<MovieResult, SearchAdapter.MovieViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieSearchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MovieViewHolder(private val binding: ItemMovieSearchBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(movie: MovieResult) {
            binding.textTitle.text = movie.title
            binding.textYear.text = movie.releaseDate?.take(4) ?: "—"
            binding.textRating.text = String.format("%.1f", movie.voteAverage)
            Glide.with(binding.root.context)
                .load(movie.posterPath?.let { RetrofitClient.IMAGE_BASE_URL + it })
                .placeholder(R.drawable.ic_movie_placeholder)
                .error(R.drawable.ic_movie_placeholder)
                .into(binding.imagePoster)
            binding.root.setOnClickListener { onMovieClick(movie) }
            binding.buttonAdd.setOnClickListener { onAddClick(movie) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<MovieResult>() {
        override fun areItemsTheSame(oldItem: MovieResult, newItem: MovieResult) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: MovieResult, newItem: MovieResult) = oldItem == newItem
    }
}
