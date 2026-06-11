package com.example.parkeetest.data

import com.example.parkeetest.domain.Movie

data class MovieResponse(val results: List<MovieDto>)

data class MovieDto(
    val id: Int,
    val title: String?,
    val overview: String?,
    val poster_path: String?,
    val backdrop_path: String?,
    val vote_average: Double?,
    val release_date: String?
) {
    fun toMovie() = Movie(
        id = id,
        title = title ?: "Unknown Title",
        overview = overview ?: "No overview available.",
        posterPath = "https://image.tmdb.org/t/p/w500${poster_path.orEmpty()}",
        backdropPath = "https://image.tmdb.org/t/p/w780${backdrop_path.orEmpty()}",
        voteAverage = vote_average ?: 0.0,
        releaseDate = release_date ?: "N/A"
    )
}