package com.example.movieapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parkeetest.domain.Movie
import com.example.parkeetest.domain.MovieUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeState(
    val popular: List<Movie> = emptyList(),
    val topRated: List<Movie> = emptyList(),
    val nowPlaying: List<Movie> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class MovieViewModel @Inject constructor(private val useCases: MovieUseCases) : ViewModel() {

    private val _homeState = MutableStateFlow(HomeState())
    val homeState: StateFlow<HomeState> = _homeState.asStateFlow()

    private val _detailMovie = MutableStateFlow<Movie?>(null)
    val detailMovie: StateFlow<Movie?> = _detailMovie.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    val favoriteMovies = useCases.getFavorites()

    init {
        loadHomeContent()
    }

    private fun loadHomeContent() {
        viewModelScope.launch {
            _homeState.value = HomeState(isLoading = true)
            try {
                val pop = useCases.getPopular()
                val top = useCases.getTopRated()
                val now = useCases.getNowPlaying()
                _homeState.value = HomeState(popular = pop, topRated = top, nowPlaying = now, isLoading = false)
            } catch (e: Exception) {
                _homeState.value = HomeState(isLoading = false)
            }
        }
    }

    fun loadMovieDetail(id: Int) {
        viewModelScope.launch {
            try {
                val movie = useCases.getDetail(id)
                _detailMovie.value = movie
                useCases.isFavorite(id).collect { _isFavorite.value = it }
            } catch (e: Exception) {
            }
        }
    }

    fun toggleFavorite(movie: Movie) {
        viewModelScope.launch {
            useCases.toggleFavorite(movie, !_isFavorite.value)
        }
    }
}