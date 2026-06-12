package com.jerkovic.spritzr.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.jerkovic.spritzr.data.model.Cocktail
import com.jerkovic.spritzr.data.remote.TheCocktailDbApi
import kotlinx.coroutines.tasks.await
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class NetworkCocktailRepository : CocktailRepository {

    // Initialize Retrofit
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://www.thecocktaildb.com/api/json/v1/1/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val api = retrofit.create(TheCocktailDbApi::class.java)

    override suspend fun getPopularCocktails(): List<Cocktail> {
        val response = api.getPopular()
        // Shuffle the list to avoid the alphabetical numbers, and grab 25 instead of 10
        return response.drinks
            ?.shuffled()
            ?.take(25)
            ?.map { it.toCocktail() }
            ?: emptyList()
    }


    override suspend fun getRandomCocktail(): Cocktail {
        val response = api.getRandom()
        return response.drinks?.firstOrNull()?.toCocktail()
            ?: throw Exception("No random cocktail found")
    }

    override suspend fun getCocktailById(id: String): Cocktail? {
        val response = api.getById(id)
        return response.drinks?.firstOrNull()?.toCocktail()
    }


    override suspend fun getCocktailsByCategory(category: String): List<Cocktail> {
        // We will use real categories now, but the API requires spaces to be underscores
        val apiCategory = category.replace(" ", "_")

        val response = api.getByCategory(apiCategory)
        return response.drinks
            ?.shuffled()
            ?.take(25)
            ?.map { it.toCocktail() }
            ?: emptyList()
    }

    // ADD THIS NEW FUNCTION:
    override suspend fun searchCocktails(query: String): List<Cocktail> {
        val response = api.searchByName(query)
        // If the search returns null (no drinks found), return an empty list
        return response.drinks?.map { it.toCocktail() } ?: emptyList()
    }

    override suspend fun getFavoriteCocktails(): List<Cocktail> {
        val userId = auth.currentUser?.uid ?: return emptyList()

        return try {
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("favorites")
                .get()
                .await() // This comes from the coroutines-play-services library!

            snapshot.toObjects(Cocktail::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun isFavorite(cocktailId: String): Boolean {
        val userId = auth.currentUser?.uid ?: return false

        return try {
            val document = firestore.collection("users")
                .document(userId)
                .collection("favorites")
                .document(cocktailId)
                .get()
                .await()

            document.exists()
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun toggleFavorite(cocktail: Cocktail, isCurrentlyFavorite: Boolean) {
        val userId = auth.currentUser?.uid ?: return

        val docRef = firestore.collection("users")
            .document(userId)
            .collection("favorites")
            .document(cocktail.id)

        try {
            if (isCurrentlyFavorite) {
                // If it IS a favorite, clicking it should remove it
                docRef.delete().await()
            } else {
                // If it IS NOT a favorite, clicking it should save it
                docRef.set(cocktail).await()
            }
        } catch (e: Exception) {
            // In a production app, you might throw this error to the UI.
            // For now, we will just silently fail if network drops.
            e.printStackTrace()
        }
    }

    override suspend fun commentFavorite(cocktail: Cocktail, comment: String) {
        val userId = auth.currentUser?.uid ?: return

        val docRef = firestore.collection("users")
            .document(userId)
            .collection("favorites")
            .document(cocktail.id)

        try {
            docRef.update(
                mapOf(
                    "comment" to comment
                ),
            ).await()

        } catch (e: Exception) {
            // In a production app, you might throw this error to the UI.
            // For now, we will just silently fail if network drops.
            e.printStackTrace()
        }
    }


    override suspend fun getFavoriteComment(cocktailId: String): String? {
        val userId = auth.currentUser?.uid ?: return null

        return try {
            val document = firestore.collection("users")
                .document(userId)
                .collection("favorites")
                .document(cocktailId)
                .get()
                .await()

            // Extract the comment string from the Firestore document
            document.getString("comment")
        } catch (e: Exception) {
            null
        }
    }
}