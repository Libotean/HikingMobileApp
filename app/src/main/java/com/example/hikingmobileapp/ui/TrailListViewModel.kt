package com.example.hikingmobileapp.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.hikingmobileapp.R
import com.example.hikingmobileapp.data.Cities
import com.example.hikingmobileapp.data.LocationSource
import com.example.hikingmobileapp.data.remote.TrailsApi
import com.example.hikingmobileapp.data.remote.bboxAround
import com.example.hikingmobileapp.data.remote.toTrailItems
import com.example.hikingmobileapp.model.City
import com.example.hikingmobileapp.model.TrailItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Starile posibile ale listei pe ecran
sealed interface TrailListUiState {
    data object Loading : TrailListUiState
    data class Success(val trails: List<TrailItem>) : TrailListUiState
    data object Error : TrailListUiState
    // "In jurul meu" nu a putut afla pozitia telefonului
    data object NoLocation : TrailListUiState
}

// Cat de departe de centrul orasului cautam trasee
private const val SEARCH_RADIUS_KM = 25.0

class TrailListViewModel(
    private val locationSource: LocationSource,
    // Numele afisat in meniu cand cautam in jurul telefonului
    private val nearMeName: String
) : ViewModel() {

    val cities: List<City> = Cities.all

    private val _selectedCity = MutableStateFlow(cities.first())
    val selectedCity: StateFlow<City> = _selectedCity

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    // Starea primita de la server (toate traseele orasului)
    private val _state = MutableStateFlow<TrailListUiState>(TrailListUiState.Loading)

    // Starea afisata: la Success pastram doar traseele al caror nume contine textul cautat
    val state: StateFlow<TrailListUiState> = combine(_state, _searchQuery) { state, query ->
        if (state is TrailListUiState.Success) {
            TrailListUiState.Success(state.trails.filter { it.name.contains(query.trim(), ignoreCase = true) })
        } else {
            state
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrailListUiState.Loading)

    // Cererea in curs; daca utilizatorul schimba repede orasul, o anulam pe cea veche
    private var loadJob: Job? = null

    init {
        loadTrails()
    }

    fun onCitySelected(city: City) {
        _selectedCity.value = city
        // Textul cautat era pentru traseele orasului vechi
        _searchQuery.value = ""
        loadTrails()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    // Publica: o foloseste si butonul "Reincearca"
    fun loadTrails() {
        val city = _selectedCity.value
        loadJob?.cancel()
        _state.value = TrailListUiState.Loading
        loadJob = viewModelScope.launch {
            _state.value = fetchTrails(city)
        }
    }

    // Chemata dupa ce utilizatorul a dat permisiunea de locatie
    fun onNearMeClick() {
        loadJob?.cancel()
        _state.value = TrailListUiState.Loading
        loadJob = viewModelScope.launch {
            val location = locationSource.getCurrentLocation()
            if (location == null) {
                _state.value = TrailListUiState.NoLocation
                return@launch
            }
            // Pozitia telefonului devine "orasul" ales, deci si "Reincearca" cauta tot aici
            val here = City(nearMeName, location.latitude, location.longitude)
            _selectedCity.value = here
            _searchQuery.value = ""
            _state.value = fetchTrails(here)
        }
    }

    // Aceeasi cautare pentru un oras sau pentru pozitia telefonului
    private suspend fun fetchTrails(city: City): TrailListUiState =
        try {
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

    companion object {
        // viewModel() nu stie singur sa-i dea sursa de locatie, asa ca ii aratam noi cum
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                TrailListViewModel(LocationSource(app), app.getString(R.string.near_me))
            }
        }
    }
}
