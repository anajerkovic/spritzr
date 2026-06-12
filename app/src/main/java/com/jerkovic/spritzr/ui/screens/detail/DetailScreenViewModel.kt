package com.jerkovic.spritzr.ui.screens.detail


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

data class DetailUiState(
    val isLoading: Boolean = true,
    val cocktail: Cocktail? = null,
    val isFavorite: Boolean = false, // Tracks if it's saved in Firestore!
    val comment: String = "", // Added this field!
    val error: String? = null
)

class DetailViewModel(
    // Manual injection fallback!
    private val repository: CocktailRepository = NetworkCocktailRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun loadCocktail(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val cocktail = repository.getCocktailById(id)
                val isFav = repository.isFavorite(id)

                // If it's a favorite, fetch the saved comment!
                val savedComment = if (isFav) {
                    repository.getFavoriteComment(id) ?: ""
                } else {
                    ""
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        cocktail = cocktail,
                        isFavorite = isFav,
                        comment = savedComment // Push it to the UI State
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = "Failed to load cocktail details.")
                }
            }
        }
    }

    fun toggleFavorite() {
        // We need an actual cocktail loaded to save it
        val currentCocktail = _uiState.value.cocktail ?: return
        val currentFavStatus = _uiState.value.isFavorite

        // OPTIMISTIC UPDATE: Instantly flip the UI state to make the app feel fast
        _uiState.update { it.copy(isFavorite = !currentFavStatus) }

        viewModelScope.launch {
            try {
                // Tell Firebase to do the actual saving/deleting
                repository.toggleFavorite(currentCocktail, currentFavStatus)
            } catch (e: Exception) {
                // If the internet drops and it fails, quietly revert the heart icon
                _uiState.update { it.copy(isFavorite = currentFavStatus) }
            }
        }
    }

    fun commentFavorite(comment: String) {
        val currentCocktail = _uiState.value.cocktail ?: return

        // Optimistic update: Update the state immediately so the UI reflects the saved comment
        _uiState.update { it.copy(comment = comment) }

        viewModelScope.launch {
            try {
                repository.commentFavorite(currentCocktail, comment)
            } catch (e: Exception) {
                // Handle failure (e.g., show a toast or revert state)
                e.printStackTrace()
            }
        }
    }
}
