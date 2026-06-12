package com.jerkovic.spritzr.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jerkovic.spritzr.data.model.Cocktail
import com.jerkovic.spritzr.data.repository.CocktailRepository
import com.jerkovic.spritzr.data.repository.NetworkCocktailRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val popularCocktails: List<Cocktail> = emptyList(),
    val categoryCocktails: List<Cocktail> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val searchResults: List<Cocktail>? = null, // Holds search results!
    val selectedCategory: String = "Cocktail", // Real API category
    val searchQuery: String = "",
    val error: String? = null
)

class HomeViewModel(
    // Reverted back to manual injection!
    private val repository: CocktailRepository = NetworkCocktailRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null // Holds our debounced search coroutine

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val popular = repository.getPopularCocktails()
                val categoryDrinks =
                    repository.getCocktailsByCategory(_uiState.value.selectedCategory)

                // Fetch favorites from Firestore and map them to a Set of IDs
                val favIds = repository.getFavoriteCocktails().map { it.id }.toSet()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        popularCocktails = popular,
                        categoryCocktails = categoryDrinks,
                        favoriteIds = favIds // <-- Save the IDs to the state
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Failed to load data.") }
            }
        }
    }

    fun onCategorySelected(category: String) {
        if (_uiState.value.selectedCategory == category) return

        _uiState.update { it.copy(selectedCategory = category, isLoading = true) }
        viewModelScope.launch {
            try {
                val categoryDrinks = repository.getCocktailsByCategory(category)
                _uiState.update { it.copy(isLoading = false, categoryCocktails = categoryDrinks) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Failed to load category.") }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }

        // Cancel any previous search that was about to happen
        searchJob?.cancel()

        // If they cleared the search bar, wipe the results and show normal home screen
        if (query.isBlank()) {
            _uiState.update { it.copy(searchResults = null) }
            return
        }

        // Start a new search job
        searchJob = viewModelScope.launch {
            delay(500) // DEBOUNCE: Wait half a second before asking the internet
            _uiState.update { it.copy(isLoading = true) }
            try {
                val results = repository.searchCocktails(query)
                _uiState.update { it.copy(isLoading = false, searchResults = results) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, searchResults = emptyList()) }
            }
        }
    }

    fun toggleFavorite(cocktail: Cocktail) {
        val currentFavs = _uiState.value.favoriteIds
        val isCurrentlyFavorite = currentFavs.contains(cocktail.id)

        // Optimistic UI update: instantly flip the state on screen!
        val newFavs = if (isCurrentlyFavorite) {
            currentFavs - cocktail.id // Remove it
        } else {
            currentFavs + cocktail.id // Add it
        }
        _uiState.update { it.copy(favoriteIds = newFavs) }

        viewModelScope.launch {
            try {
                repository.toggleFavorite(cocktail, isCurrentlyFavorite)
            } catch (e: Exception) {
                // If it fails, revert the UI state silently
                _uiState.update { it.copy(favoriteIds = currentFavs) }
            }
        }
    }
}