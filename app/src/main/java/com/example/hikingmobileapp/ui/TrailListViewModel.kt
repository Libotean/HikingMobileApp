package com.example.hikingmobileapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hikingmobileapp.data.Cities
import com.example.hikingmobileapp.data.remote.TrailsApi
import com.example.hikingmobileapp.data.remote.bboxAround
import com.example.hikingmobileapp.data.remote.toTrailItems
import com.example.hikingmobileapp.model.City
import com.example.hikingmobileapp.model.TrailItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Cele 3 stari posibile ale listei pe ecran
sealed interface TrailListUiState {
    data object Loading : TrailListUiState
    data class Success(val trails: List<TrailItem>) : TrailListUiState
    data object Error : TrailListUiState
}

// Cat de departe de centrul orasului cautam trasee
private const val SEARCH_RADIUS_KM = 25.0

class TrailListViewModel : ViewModel() {

    val cities: List<City> = Cities.all

    private val _selectedCity = MutableStateFlow(cities.first())
    val selectedCity: StateFlow<City> = _selectedCity

    private val _state = MutableStateFlow<TrailListUiState>(TrailListUiState.Loading)
    val state: StateFlow<TrailListUiState> = _state

    // Cererea in curs; daca utilizatorul schimba repede orasul, o anulam pe cea veche
    private var loadJob: Job? = null

    init {
        loadTrails()
    }

    fun onCitySelected(city: City) {
        _selectedCity.value = city
        loadTrails()
    }

    // Publica: o foloseste si butonul "Reincearca"
    fun loadTrails() {
        val city = _selectedCity.value
        loadJob?.cancel()
        _state.value = TrailListUiState.Loading
        loadJob = viewModelScope.launch {
            _state.value = try {
                val bbox = bboxAround(city.lat, city.lon, SEARCH_RADIUS_KM)
                val response = TrailsApi.instance.getTrailsInArea(bbox)
                TrailListUiState.Success(toTrailItems(response.results))
            } catch (e: IOException) {
                // fara internet sau serverul nu raspunde
                TrailListUiState.Error
            } catch (e: HttpException) {
                // serverul a raspuns cu eroare (4xx, 5xx)
                TrailListUiState.Error
            }
        }
    }
}
