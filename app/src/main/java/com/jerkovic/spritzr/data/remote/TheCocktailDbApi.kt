package com.jerkovic.spritzr.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface TheCocktailDbApi {

    // Proxy for "Popular" - fetches alcoholic drinks
    @GET("filter.php?a=Alcoholic")
    suspend fun getPopular(): DrinkResponse

    // Fetch by category (e.g., "Cocktail", "Ordinary_Drink")
    @GET("filter.php")
    suspend fun getByCategory(@Query("c") category: String): DrinkResponse

    // Get a random drink
    @GET("random.php")
    suspend fun getRandom(): DrinkResponse

    // Lookup full details by ID
    @GET("lookup.php")
    suspend fun getById(@Query("i") id: String): DrinkResponse

    @GET("search.php")
    suspend fun searchByName(@Query("s") query: String): DrinkResponse
}