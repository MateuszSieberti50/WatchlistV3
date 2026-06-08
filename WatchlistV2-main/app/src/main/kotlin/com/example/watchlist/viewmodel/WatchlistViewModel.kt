package com.example.watchlist.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.watchlist.data.Movie
import com.example.watchlist.data.MovieRepository
import kotlinx.coroutines.launch

class WatchlistViewModel(private val repository: MovieRepository) : ViewModel() {
    val watchlist: LiveData<List<Movie>> = repository.watchlist

    fun removeFromWatchlist(movieId: Int) {
        viewModelScope.launch {
            repository.removeFromWatchlist(movieId)
        }
    }

    fun rateMovie(movieId: Int, rating: Float) {
        viewModelScope.launch {
            repository.rateMovie(movieId, rating)
        }
    }
}
