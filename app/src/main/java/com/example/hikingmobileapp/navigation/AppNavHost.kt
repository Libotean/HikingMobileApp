package com.example.hikingmobileapp.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.hikingmobileapp.R
import com.example.hikingmobileapp.ui.FavoritesViewModel
import com.example.hikingmobileapp.ui.TrailDetailViewModel
import com.example.hikingmobileapp.ui.TrailDetailsUiState
import com.example.hikingmobileapp.ui.TrailListViewModel
import com.example.hikingmobileapp.ui.screens.FavoritesScreen
import com.example.hikingmobileapp.ui.screens.TrailDetailScreen
import com.example.hikingmobileapp.ui.screens.TrailListScreen
import com.example.hikingmobileapp.ui.screens.TrailMapScreen

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    // Creat aici, deasupra NavHost: detaliul si ecranul Favorite folosesc acelasi ViewModel
    val favoritesViewModel: FavoritesViewModel = viewModel(factory = FavoritesViewModel.Factory)
    val favorites by favoritesViewModel.favorites.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = TrailList,
        modifier = modifier
    ) {
        composable<TrailList> {
            val listViewModel: TrailListViewModel = viewModel(factory = TrailListViewModel.Factory)
            val selectedCity by listViewModel.selectedCity.collectAsStateWithLifecycle()
            val searchQuery by listViewModel.searchQuery.collectAsStateWithLifecycle()
            val state by listViewModel.state.collectAsStateWithLifecycle()
            val context = LocalContext.current
            // Cere permisiunea de locatie; daca e deja data, raspunsul vine imediat, fara fereastra
            val locationPermission = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { granted ->
                // Ajunge oricare: cea aproximativa e destul pentru o raza de 25 km
                if (granted.values.any { it }) listViewModel.onNearMeClick()
                else Toast.makeText(context, R.string.location_denied, Toast.LENGTH_SHORT).show()
            }
            TrailListScreen(
                cities = listViewModel.cities,
                selectedCity = selectedCity,
                onCitySelected = listViewModel::onCitySelected,
                onNearMeClick = {
                    locationPermission.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                },
                searchQuery = searchQuery,
                onSearchQueryChange = listViewModel::onSearchQueryChange,
                state = state,
                onRetry = listViewModel::loadTrails,
                onTrailClick = { id -> navController.navigate(TrailDetail(id)) },
                onFavoritesClick = { navController.navigate(Favorites) }
            )
        }

        composable<TrailDetail> { backStackEntry ->
            val detail: TrailDetail = backStackEntry.toRoute()
            // Creat aici, deci traieste cat ecranul de detaliu; primeste id-ul din ruta
            val detailViewModel: TrailDetailViewModel = viewModel()
            val details by detailViewModel.details.collectAsStateWithLifecycle()
            val weather by detailViewModel.weather.collectAsStateWithLifecycle()
            TrailDetailScreen(
                details = details,
                isFavorite = favorites.any { it.trailId == detail.id },
                weather = weather,
                onRetry = detailViewModel::loadDetails,
                onToggleFavorite = favoritesViewModel::onToggleFavorite,
                onMapClick = { navController.navigate(TrailMapRoute(detail.id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable<TrailMapRoute> { backStackEntry ->
            // Detaliul e inca pe stiva, sub harta: luam ViewModel-ul LUI, cu traseul deja incarcat,
            // ca sa nu cerem traseul inca o data de la server
            val detailEntry = remember(backStackEntry) { navController.getBackStackEntry<TrailDetail>() }
            val detailViewModel: TrailDetailViewModel = viewModel(detailEntry)
            val details by detailViewModel.details.collectAsStateWithLifecycle()
            // Pe harta se ajunge doar din detaliul incarcat, deci starea e Success
            val lines = (details as? TrailDetailsUiState.Success)?.details?.lines.orEmpty()
            // Aceeasi verificare ca in TrailMap: permisiunea se cere doar la "In jurul meu"
            val hasLocationPermission = ContextCompat.checkSelfPermission(
                LocalContext.current, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            TrailMapScreen(
                lines = lines,
                hasLocationPermission = hasLocationPermission,
                onBack = { navController.popBackStack() }
            )
        }

        composable<Favorites> {
            FavoritesScreen(
                trails = favorites,
                onTrailClick = { id -> navController.navigate(TrailDetail(id)) },
                onRemove = favoritesViewModel::onRemove,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
