package com.example.parkeetest.domain
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    suspend fun getPopularMovies(): List<Movie>
    suspend fun getTopRatedMovies(): List<Movie>
    suspend fun getNowPlayingMovies(): List<Movie>
    suspend fun getMovieDetail(movieId: Int): Movie

    fun getFavoriteMovies(): Flow<List<Movie>>
    suspend fun insertFavoriteMovie(movie: Movie)
    suspend fun deleteFavoriteMovie(movie: Movie)
    fun isMovieFavorite(movieId: Int): Flow<Boolean>
}