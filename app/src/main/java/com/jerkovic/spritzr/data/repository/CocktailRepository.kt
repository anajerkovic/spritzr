package com.jerkovic.spritzr.data.repository

import com.jerkovic.spritzr.data.model.Cocktail

interface CocktailRepository {
    suspend fun getPopularCocktails(): List<Cocktail>
    suspend fun getCocktailsByCategory(category: String): List<Cocktail>
    suspend fun getRandomCocktail(): Cocktail
    suspend fun getCocktailById(id: String): Cocktail?
    suspend fun searchCocktails(query: String): List<Cocktail>

    // Updated Favorites functions
    suspend fun getFavoriteCocktails(): List<Cocktail>
    suspend fun isFavorite(cocktailId: String): Boolean
    suspend fun toggleFavorite(cocktail: Cocktail, isCurrentlyFavorite: Boolean)
    suspend fun commentFavorite(cocktail: Cocktail, comment: String)
    suspend fun getFavoriteComment(cocktailId: String): String?
}