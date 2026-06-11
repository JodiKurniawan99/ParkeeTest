package com.example.parkeetest.data

import com.example.parkeetest.domain.Movie
import com.example.parkeetest.domain.MovieRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
    private val api: MovieApiService,
    private val dao: MovieDao
) : MovieRepository {

    override suspend fun getPopularMovies(): List<Movie> =
        api.getPopularMovies().results.map { it.toMovie() }

    override suspend fun getTopRatedMovies(): List<Movie> =
        api.getTopRatedMovies().results.map { it.toMovie() }

    override suspend fun getNowPlayingMovies(): List<Movie> =
        api.getNowPlayingMovies().results.map { it.toMovie() }

    override suspend fun getMovieDetail(movieId: Int): Movie {
        return api.getMovieDetails(movieId).toMovie()
    }

    override fun getFavoriteMovies(): Flow<List<Movie>> {
        return dao.getFavoriteMovies().map { entities ->
            entities.map { Movie(it.id, it.title, it.overview, it.posterPath, it.backdropPath, it.voteAverage, it.releaseDate, true) }
        }
    }

    override suspend fun insertFavoriteMovie(movie: Movie) {
        dao.insertFavorite(FavoriteMovieEntity(movie.id, movie.title, movie.overview, movie.posterPath, movie.backdropPath, movie.voteAverage, movie.releaseDate))
    }

    override suspend fun deleteFavoriteMovie(movie: Movie) {
        dao.deleteFavorite(FavoriteMovieEntity(movie.id, movie.title, movie.overview, movie.posterPath, movie.backdropPath, movie.voteAverage, movie.releaseDate))
    }

    override fun isMovieFavorite(movieId: Int): Flow<Boolean> = dao.isFavorite(movieId)
}