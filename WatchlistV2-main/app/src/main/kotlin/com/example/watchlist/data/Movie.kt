package com.example.watchlist.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class Movie(
    @PrimaryKey val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val releaseDate: String?,
    val voteAverage: Double,
    val isInWatchlist: Boolean = false,
    val userRating: Float = 0f,
    val isWatched: Boolean = false
)
