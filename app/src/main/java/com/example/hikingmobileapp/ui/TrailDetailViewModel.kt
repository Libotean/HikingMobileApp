package com.example.hikingmobileapp.ui

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.hikingmobileapp.R
import com.example.hikingmobileapp.data.remote.CurrentWeather
import com.example.hikingmobileapp.data.remote.TrailsApi
import com.example.hikingmobileapp.data.remote.WeatherApi
import com.example.hikingmobileapp.data.remote.toTrailDetails
import com.example.hikingmobileapp.model.TrailDetails
import com.example.hikingmobileapp.navigation.TrailDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.SerializationException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Cele 3 stari posibile ale vremii pe ecran
sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val weather: CurrentWeather) : WeatherUiState
    data object Error : WeatherUiState
}

// Cele 3 stari posibile ale detaliilor traseului pe ecran
sealed interface TrailDetailsUiState {
    data object Loading : TrailDetailsUiState
    data class Success(val details: TrailDetails) : TrailDetailsUiState
    data object Error : TrailDetailsUiState
}

// SavedStateHandle vine de la navigare si contine ruta TrailDetail, deci si id-ul traseului
class TrailDetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val trailId = savedStateHandle.toRoute<TrailDetail>().id

    private val _details = MutableStateFlow<TrailDetailsUiState>(TrailDetailsUiState.Loading)
    val details: StateFlow<TrailDetailsUiState> = _details

    private val _weather = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weather: StateFlow<WeatherUiState> = _weather

    init {
        loadDetails()
    }

    // Publica: o foloseste si butonul "Reincearca"
    fun loadDetails() {
        _details.value = TrailDetailsUiState.Loading
        _weather.value = WeatherUiState.Loading
        viewModelScope.launch {
            val details = try {
                toTrailDetails(TrailsApi.instance.getTrailDetails(trailId))
            } catch (e: IOException) {
                // fara internet sau serverul nu raspunde
                null
            } catch (e: HttpException) {
                // serverul a raspuns cu eroare (4xx, 5xx)
                null
            } catch (e: SerializationException) {
                // JSON-ul are alta forma decat clasele noastre (trasee foarte complicate)
                null
            }

            if (details == null) {
                _details.value = TrailDetailsUiState.Error
                _weather.value = WeatherUiState.Error
                return@launch
            }
            _details.value = TrailDetailsUiState.Success(details)
            // Vremea abia acum: avem nevoie de coordonatele startului din detalii
            _weather.value = loadWeather(details)
        }
    }

    private suspend fun loadWeather(details: TrailDetails): WeatherUiState {
        val lat = details.startLat ?: return WeatherUiState.Error
        val lon = details.startLon ?: return WeatherUiState.Error
        return try {
            WeatherUiState.Success(WeatherApi.instance.getCurrentWeather(lat, lon).current)
        } catch (e: IOException) {
            WeatherUiState.Error
        } catch (e: HttpException) {
            WeatherUiState.Error
        }
    }
}

// Codurile WMO trimise de Open-Meteo, grupate in cateva descrieri
@StringRes
fun weatherDescription(code: Int): Int = when (code) {
    0 -> R.string.weather_clear
    1, 2, 3 -> R.string.weather_cloudy
    45, 48 -> R.string.weather_fog
    in 51..67, in 80..82 -> R.string.weather_rain
    in 71..77, 85, 86 -> R.string.weather_snow
    in 95..99 -> R.string.weather_storm
    else -> R.string.weather_unknown
}
