package com.example.hikingmobileapp.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.hikingmobileapp.data.FavoriteDao
import com.example.hikingmobileapp.data.FavoriteTrail
import com.example.hikingmobileapp.data.HikingDatabase
import com.example.hikingmobileapp.model.TrailDetails
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(private val dao: FavoriteDao) : ViewModel() {

    // Room da un Flow cu favoritele (deja cu nume si marcaj); il tinem ca StateFlow
    val favorites: StateFlow<List<FavoriteTrail>> =
        dao.getAll()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    fun onToggleFavorite(trail: TrailDetails) {
        viewModelScope.launch {
            val existing = favorites.value.find { it.trailId == trail.id }
            if (existing != null) dao.delete(existing)
            else dao.insert(FavoriteTrail(trail.id, trail.name, trail.marking))
        }
    }

    fun onRemove(id: Int) {
        viewModelScope.launch {
            favorites.value.find { it.trailId == id }?.let { dao.delete(it) }
        }
    }

    companion object {
        // viewModel() nu stie singur sa-i dea DAO-ul, asa ca ii aratam noi cum
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                FavoritesViewModel(HikingDatabase.getDatabase(app).favoriteDao())
            }
        }
    }
}
