package com.example.hikingmobileapp.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.hikingmobileapp.R
import com.example.hikingmobileapp.ui.theme.HikingMobileAppTheme

@Composable
fun WeatherCard(
    isLoading: Boolean,
    temperature: Double?,
    windSpeed: Double?,
    description: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.weather_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            when {
                isLoading -> Text(stringResource(R.string.weather_loading))
                temperature == null || windSpeed == null ->
                    Text(stringResource(R.string.weather_unavailable))
                else -> {
                    Text(
                        text = stringResource(R.string.weather_temperature, temperature),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(description)
                    Text(stringResource(R.string.weather_wind, windSpeed))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherCardPreview() {
    HikingMobileAppTheme {
        WeatherCard(isLoading = false, temperature = 12.5, windSpeed = 18.0, description = "Cer senin")
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherCardLoadingPreview() {
    HikingMobileAppTheme {
        WeatherCard(isLoading = true, temperature = null, windSpeed = null, description = "")
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherCardUnavailablePreview() {
    HikingMobileAppTheme {
        WeatherCard(isLoading = false, temperature = null, windSpeed = null, description = "")
    }
}
