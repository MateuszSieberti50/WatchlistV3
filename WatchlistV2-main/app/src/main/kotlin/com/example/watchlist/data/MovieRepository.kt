package com.example.watchlist.data

import androidx.lifecycle.LiveData
import com.example.watchlist.api.MovieDetails
import com.example.watchlist.api.MovieResult
import com.example.watchlist.api.RetrofitClient

class MovieRepository(private val movieDao: MovieDao, private val apiKey: String) {
    val watchlist: LiveData<List<Movie>> = movieDao.getWatchlist()

    suspend fun searchMovies(query: String): List<MovieResult> {
        return RetrofitClient.api.searchMovies(apiKey, query).results
    }

    suspend fun getMovieDetails(movieId: Int): MovieDetails {
        return RetrofitClient.api.getMovieDetails(movieId, apiKey)
    }

    suspend fun addToWatchlist(movie: Movie) {
        val existing = movieDao.getMovieById(movie.id)
        if (existing != null) {
            movieDao.updateWatchlistStatus(movie.id, true)
        } else {
            movieDao.insertMovie(movie.copy(isInWatchlist = true))
        }
    }

    suspend fun removeFromWatchlist(movieId: Int) {
        movieDao.updateWatchlistStatus(movieId, false)
    }

    suspend fun rateMovie(movieId: Int, rating: Float) {
        movieDao.updateRating(movieId, rating)
    }

    suspend fun getLocalMovie(movieId: Int): Movie? {
        return movieDao.getMovieById(movieId)
    }
}
