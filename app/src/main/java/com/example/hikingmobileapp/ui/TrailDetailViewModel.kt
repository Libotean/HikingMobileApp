package com.example.hikingmobileapp.ui

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.hikingmobileapp.R
import com.example.hikingmobileapp.data.TrailRepository
import com.example.hikingmobileapp.data.remote.CurrentWeather
import com.example.hikingmobileapp.data.remote.WeatherApi
import com.example.hikingmobileapp.navigation.TrailDetail
import kotlinx.coroutines.flow.MutableStateFlow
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

// SavedStateHandle vine de la navigare si contine ruta TrailDetail, deci si id-ul traseului
class TrailDetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val trailId = savedStateHandle.toRoute<TrailDetail>().id

    private val _weather = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weather: StateFlow<WeatherUiState> = _weather

    init {
        loadWeather()
    }

    fun loadWeather() {
        val trail = TrailRepository.getById(trailId) ?: return
        _weather.value = WeatherUiState.Loading
        viewModelScope.launch {
            _weather.value = try {
                val response = WeatherApi.instance.getCurrentWeather(trail.lat, trail.lon)
                WeatherUiState.Success(response.current)
            } catch (e: IOException) {
                // fara internet sau serverul nu raspunde
                WeatherUiState.Error
            } catch (e: HttpException) {
                // serverul a raspuns cu eroare (4xx, 5xx)
                WeatherUiState.Error
            }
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
