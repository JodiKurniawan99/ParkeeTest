package com.example.parkeetest.domain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MovieUseCasesTest {

    private lateinit var movieRepository: MovieRepository
    private lateinit var movieUseCases: MovieUseCases

    private val sampleMovie = Movie(
        id = 1339713,
        title = "Obsession",
        overview = "After breaking the mysterious 'One Wish Willow'...",
        posterPath = "https://image.tmdb.org/t/p/w500/bRwnj8WEKBCvmfeUNOukJPwB43K.jpg",
        backdropPath = "https://image.tmdb.org/t/p/w780/4k99kV4R1bbbrsnjR205v91Xbin.jpg",
        voteAverage = 7.9,
        releaseDate = "2026-05-13"
    )

    @Before
    fun setUp() {
        movieRepository = mockk(relaxed = true)
        movieUseCases = MovieUseCases(movieRepository)
    }

    @Test
    fun `getPopular should return list of movies from repository`() = runTest {
        val expectedList = listOf(sampleMovie)
        coEvery { movieRepository.getPopularMovies() } returns expectedList

        val actualList = movieUseCases.getPopular()

        assertEquals(expectedList, actualList)
        coVerify(exactly = 1) { movieRepository.getPopularMovies() }
    }

    @Test
    fun `toggleFavorite to True should trigger insert into repository database`() = runTest {
        movieUseCases.toggleFavorite(sampleMovie, isFav = true)

        coVerify(exactly = 1) { movieRepository.insertFavoriteMovie(any()) }
        coVerify(exactly = 0) { movieRepository.deleteFavoriteMovie(any()) }
    }

    @Test
    fun `toggleFavorite to False should trigger deletion from repository database`() = runTest {
        movieUseCases.toggleFavorite(sampleMovie, isFav = false)

        coVerify(exactly = 1) { movieRepository.deleteFavoriteMovie(any()) }
        coVerify(exactly = 0) { movieRepository.insertFavoriteMovie(any()) }
    }
}