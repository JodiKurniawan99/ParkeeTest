package com.example.parkeetest



import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.movieapp.presentation.MovieViewModel
import com.example.parkeetest.presentation.DetailScreen
import com.example.parkeetest.presentation.FavoriteScreen
import com.example.parkeetest.presentation.HomeScreen
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val viewModel: MovieViewModel = hiltViewModel()

            NavHost(navController = navController, startDestination = "home") {
                composable("home") { HomeScreen(navController, viewModel) }
                composable("favorite") { FavoriteScreen(navController, viewModel) }
                composable(
                    route = "detail/{movieId}",
                    arguments = listOf(navArgument("movieId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getInt("movieId") ?: 0
                    DetailScreen(movieId = id, navController = navController, viewModel = viewModel)
                }
            }
        }
    }
}