package com.example.hikingmobileapp.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

import com.example.hikingmobileapp.R
import com.example.hikingmobileapp.data.remote.CurrentWeather
import com.example.hikingmobileapp.model.TrailDetails
import com.example.hikingmobileapp.ui.TrailDetailsUiState
import com.example.hikingmobileapp.ui.WeatherUiState
import com.example.hikingmobileapp.ui.components.TrailMap
import com.example.hikingmobileapp.ui.components.WeatherCard
import com.example.hikingmobileapp.ui.weatherDescription
import com.example.hikingmobileapp.ui.theme.HikingMobileAppTheme
import org.osmdroid.util.GeoPoint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrailDetailScreen(
    details: TrailDetailsUiState,
    isFavorite: Boolean,
    weather: WeatherUiState,
    onRetry: () -> Unit,
    // Ecranul trimite inapoi traseul afisat, ca favoritul sa se salveze cu nume si marcaj
    onToggleFavorite: (TrailDetails) -> Unit,
    onMapClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
){
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.trail_details)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.back)
                    )
                }
            },
            // Scaffold-ul din MainActivity lasa deja loc pentru bara de stare
            windowInsets = WindowInsets(0)
        )

        // Bara de sus (cu back) se vede mereu; dedesubt, ce se potriveste starii
        when (details) {
            TrailDetailsUiState.Loading ->
                Text(stringResource(R.string.trail_loading), modifier = Modifier.padding(24.dp))

            TrailDetailsUiState.Error ->
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(stringResource(R.string.trail_error))
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onRetry) {
                        Text(stringResource(R.string.retry))
                    }
                }

            is TrailDetailsUiState.Success ->
                TrailDetailsContent(
                    details = details.details,
                    isFavorite = isFavorite,
                    weather = weather,
                    onToggleFavorite = { onToggleFavorite(details.details) },
                    onMapClick = onMapClick
                )
        }
    }
}

@Composable
private fun TrailDetailsContent(
    details: TrailDetails,
    isFavorite: Boolean,
    weather: WeatherUiState,
    onToggleFavorite: () -> Unit,
    onMapClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = details.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        if (details.itinerary.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = details.itinerary.joinToString(" – "),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(24.dp))

        Text(stringResource(R.string.trail_length, details.lengthKm))
        Spacer(modifier = Modifier.height(12.dp))
        Text(stringResource(R.string.trail_marking, details.marking))

        // Unele trasee nu au puncte; atunci nu are ce sa arate harta
        if (details.lines.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            TrailMap(
                lines = details.lines,
                onClick = onMapClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Din starea ViewModel-ului scoatem valorile simple pe care le cere WeatherCard
        val current = (weather as? WeatherUiState.Success)?.weather
        WeatherCard(
            isLoading = weather is WeatherUiState.Loading,
            temperature = current?.temperature,
            windSpeed = current?.windSpeed,
            description = current?.let { stringResource(weatherDescription(it.weatherCode)) } ?: ""
        )

        // Unele trasee nu au descriere
        if (!details.description.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = details.description,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isFavorite) {
            OutlinedButton(onClick = onToggleFavorite) {
                Text(stringResource(R.string.remove_favorite))
            }
        } else {
            Button(onClick = onToggleFavorite) {
                Text(stringResource(R.string.add_favorite))
            }
        }
    }
}

private val previewDetails = TrailDetails(
    id = 9724838,
    name = "sat Breb – Varful Gutai",
    marking = "Triunghi albastru",
    lengthKm = 8.7,
    description = "sat Breb – Valea Sunatoarelor – Varful Pietrarul – Varful Gutai",
    itinerary = listOf("Sat Breb", "Varful Gutai"),
    lines = listOf(listOf(GeoPoint(47.73, 23.88), GeoPoint(47.75, 23.90)))
)

@Preview(showBackground = true)
@Composable
fun TrailDetailScreenPreview() {
    HikingMobileAppTheme {
        TrailDetailScreen(
            details = TrailDetailsUiState.Success(previewDetails),
            isFavorite = false,
            weather = WeatherUiState.Success(CurrentWeather(temperature = 4.1, weatherCode = 2, windSpeed = 5.8)),
            onRetry = {},
            onToggleFavorite = {},
            onMapClick = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TrailDetailScreenLoadingPreview() {
    HikingMobileAppTheme {
        TrailDetailScreen(
            details = TrailDetailsUiState.Loading,
            isFavorite = false,
            weather = WeatherUiState.Loading,
            onRetry = {},
            onToggleFavorite = {},
            onMapClick = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TrailDetailScreenErrorPreview() {
    HikingMobileAppTheme {
        TrailDetailScreen(
            details = TrailDetailsUiState.Error,
            isFavorite = false,
            weather = WeatherUiState.Error,
            onRetry = {},
            onToggleFavorite = {},
            onMapClick = {},
            onBack = {}
        )
    }
}
