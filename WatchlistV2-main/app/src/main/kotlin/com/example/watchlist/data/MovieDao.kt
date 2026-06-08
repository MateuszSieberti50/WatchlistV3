package com.example.watchlist.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies WHERE isInWatchlist = 1")
    fun getWatchlist(): LiveData<List<Movie>>

    @Query("SELECT * FROM movies WHERE id = :movieId")
    suspend fun getMovieById(movieId: Int): Movie?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovie(movie: Movie)

    @Update
    suspend fun updateMovie(movie: Movie)

    @Delete
    suspend fun deleteMovie(movie: Movie)

    @Query("UPDATE movies SET isInWatchlist = :isInWatchlist WHERE id = :movieId")
    suspend fun updateWatchlistStatus(movieId: Int, isInWatchlist: Boolean)

    @Query("UPDATE movies SET userRating = :rating, isWatched = 1 WHERE id = :movieId")
    suspend fun updateRating(movieId: Int, rating: Float)
}
