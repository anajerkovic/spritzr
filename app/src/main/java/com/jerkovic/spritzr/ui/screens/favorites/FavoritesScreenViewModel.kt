package com.jerkovic.spritzr.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jerkovic.spritzr.data.model.Cocktail
import com.jerkovic.spritzr.data.repository.CocktailRepository
import com.jerkovic.spritzr.data.repository.NetworkCocktailRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val isLoading: Boolean = true,
    val favorites: List<Cocktail> = emptyList(),
    val error: String? = null
)

class FavoritesViewModel(
    private val repository: CocktailRepository = NetworkCocktailRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    fun loadFavorites() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                // Fetch the list directly from Firestore!
                val favs = repository.getFavoriteCocktails()
                _uiState.update { it.copy(isLoading = false, favorites = favs) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Failed to load favorites.") }
            }
        }
    }
    fun removeFavorite(cocktail: Cocktail) {
        // Optimistically remove it from the list on screen
        val currentList = _uiState.value.favorites
        _uiState.update { it.copy(favorites = currentList.filter { c -> c.id != cocktail.id }) }

        viewModelScope.launch {
            try {
                // Tell Firebase to delete it (isCurrentlyFavorite = true)
                repository.toggleFavorite(cocktail, true)
            } catch (e: Exception) {
                // Revert if failed
                _uiState.update { it.copy(favorites = currentList) }
            }
        }
    }
}