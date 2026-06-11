package com.example.parkeetest.presentation


import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.movieapp.presentation.MovieViewModel
import com.example.parkeetest.domain.Movie

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: MovieViewModel) {
    val state by viewModel.homeState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ParkeeTest", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { navController.navigate("favorite") }) {
                        Icon(Icons.Default.Favorite, contentDescription = "Favorites", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                item { MovieSection("Popular Movies", state.popular, isLong = true) { navController.navigate("detail/${it.id}") } }
                item { MovieSection("Top Rated", state.topRated, isSquare = true) { navController.navigate("detail/${it.id}") } }
                item { MovieSection("Now Playing", state.nowPlaying) { navController.navigate("detail/${it.id}") } }
            }
        }
    }
}

@Composable
fun MovieSection(title: String, movies: List<Movie>, isLong: Boolean = false, isSquare: Boolean = false, onMovieClick: (Movie) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), fontWeight = FontWeight.Bold)
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(movies) { movie ->
                val cardModifier = if (isLong) Modifier.width(160.dp).height(240.dp) else if (isSquare) Modifier.size(140.dp) else Modifier.width(120.dp).height(180.dp)
                Card(shape = RoundedCornerShape(12.dp), modifier = cardModifier.clickable { onMovieClick(movie) }) {
                    AsyncImage(model = movie.posterPath, contentDescription = movie.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(movieId: Int, navController: NavController, viewModel: MovieViewModel) {
    LaunchedEffect(movieId) { viewModel.loadMovieDetail(movieId) }
    val movie by viewModel.detailMovie.collectAsState()
    val isFav by viewModel.isFavorite.collectAsState()
    val context = LocalContext.current

    movie?.let { detail ->
        Scaffold(
            topBar = { TopAppBar(title = { Text(detail.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }) }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(250.dp)) {
                    AsyncImage(model = detail.backdropPath, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(detail.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Row {
                        IconButton(onClick = { viewModel.toggleFavorite(detail) }) {
                            Icon(if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Fav", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { shareMovie(context, detail) }) {
                            Icon(Icons.Default.Share, contentDescription = "Share")
                        }
                    }
                }
                Text("Release Date: ${detail.releaseDate}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                Spacer(Modifier.height(8.dp))
                Text(detail.overview, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteScreen(navController: NavController, viewModel: MovieViewModel) {
    val favorites by viewModel.favoriteMovies.collectAsState(initial = emptyList())

    Scaffold(topBar = { TopAppBar(title = { Text("Favorites") }) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(favorites) { movie ->
                Card(modifier = Modifier.fillMaxWidth().height(100.dp).clickable { navController.navigate("detail/${movie.id}") }) {
                    Row {
                        AsyncImage(model = movie.posterPath, contentDescription = null, modifier = Modifier.width(70.dp).fillMaxHeight(), contentScale = ContentScale.Crop)
                        Column(Modifier.padding(8.dp).fillMaxSize(), verticalArrangement = Arrangement.Center) {
                            Text(movie.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(movie.overview, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

private fun shareMovie(context: Context, movie: Movie) {
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, "Check out this movie: ${movie.title}\n\n${movie.overview}")
        type = "text/plain"
    }
    context.startActivity(Intent.createChooser(sendIntent, null))
}