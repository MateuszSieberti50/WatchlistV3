package com.example.watchlist.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.watchlist.api.MovieDetails
import com.example.watchlist.data.Movie
import com.example.watchlist.data.MovieRepository
import kotlinx.coroutines.launch

class DetailViewModel(private val repository: MovieRepository) : ViewModel() {
    private val _movieDetails = MutableLiveData<MovieDetails?>()
    val movieDetails: LiveData<MovieDetails?> = _movieDetails

    private val _localMovie = MutableLiveData<Movie?>()
    val localMovie: LiveData<Movie?> = _localMovie

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadMovie(movieId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val details = repository.getMovieDetails(movieId)
                _movieDetails.value = details
                _localMovie.value = repository.getLocalMovie(movieId)
            } catch (e: Exception) {
                _error.value = "Błąd ładowania: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addToWatchlist(movie: MovieDetails) {
        viewModelScope.launch {
            val m = Movie(
                id = movie.id,
                title = movie.title,
                overview = movie.overview,
                posterPath = movie.posterPath,
                releaseDate = movie.releaseDate,
                voteAverage = movie.voteAverage
            )
            repository.addToWatchlist(m)
            _localMovie.value = repository.getLocalMovie(movie.id)
        }
    }

    fun removeFromWatchlist(movieId: Int) {
        viewModelScope.launch {
            repository.removeFromWatchlist(movieId)
            _localMovie.value = repository.getLocalMovie(movieId)
        }
    }

    fun rateMovie(movieId: Int, rating: Float) {
        viewModelScope.launch {
            repository.rateMovie(movieId, rating)
            _localMovie.value = repository.getLocalMovie(movieId)
        }
    }
}
