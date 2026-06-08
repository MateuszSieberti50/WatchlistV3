package com.example.watchlist.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.watchlist.api.MovieResult
import com.example.watchlist.data.Movie
import com.example.watchlist.data.MovieRepository
import kotlinx.coroutines.launch

class SearchViewModel(private val repository: MovieRepository) : ViewModel() {
    private val _searchResults = MutableLiveData<List<MovieResult>>()
    val searchResults: LiveData<List<MovieResult>> = _searchResults

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun searchMovies(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val results = repository.searchMovies(query)
                _searchResults.value = results
            } catch (e: Exception) {
                _error.value = "Błąd wyszukiwania: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addToWatchlist(movieResult: MovieResult) {
        viewModelScope.launch {
            val movie = Movie(
                id = movieResult.id,
                title = movieResult.title,
                overview = movieResult.overview,
                posterPath = movieResult.posterPath,
                releaseDate = movieResult.releaseDate,
                voteAverage = movieResult.voteAverage
            )
            repository.addToWatchlist(movie)
        }
    }
}
