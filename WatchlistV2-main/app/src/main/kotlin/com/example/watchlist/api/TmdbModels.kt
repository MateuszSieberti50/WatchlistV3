package com.example.watchlist.api

import com.google.gson.annotations.SerializedName

data class SearchResponse(
    @SerializedName("results") val results: List<MovieResult>,
    @SerializedName("total_results") val totalResults: Int
)

data class MovieResult(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("overview") val overview: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("vote_average") val voteAverage: Double
)

data class MovieDetails(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("overview") val overview: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName("runtime") val runtime: Int?,
    @SerializedName("genres") val genres: List<Genre>?,
    @SerializedName("tagline") val tagline: String?
)

data class Genre(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String
)
