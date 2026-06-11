package com.example.parkeetest.domain

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MovieUseCases @Inject constructor(private val repository: MovieRepository) {
    suspend fun getPopular() = repository.getPopularMovies()
    suspend fun getTopRated() = repository.getTopRatedMovies()
    suspend fun getNowPlaying() = repository.getNowPlayingMovies()
    suspend fun getDetail(id: Int) = repository.getMovieDetail(id)

    fun getFavorites(): Flow<List<Movie>> = repository.getFavoriteMovies()
    suspend fun toggleFavorite(movie: Movie, isFav: Boolean) {
        if (isFav) repository.insertFavoriteMovie(movie.copy(isFavorite = true))
        else repository.deleteFavoriteMovie(movie)
    }
    fun isFavorite(id: Int): Flow<Boolean> = repository.isMovieFavorite(id)
}