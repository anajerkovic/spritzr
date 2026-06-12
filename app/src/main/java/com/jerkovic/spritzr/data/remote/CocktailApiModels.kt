package com.jerkovic.spritzr.data.remote

import com.google.gson.annotations.SerializedName
import com.jerkovic.spritzr.data.model.Cocktail

// The API always wraps the list inside a "drinks" object
data class DrinkResponse(
    @SerializedName("drinks") val drinks: List<DrinkDto>?
)

// This matches the exact keys from TheCocktailDB
data class DrinkDto(
    @SerializedName("idDrink") val idDrink: String,
    @SerializedName("strDrink") val strDrink: String?,
    @SerializedName("strDrinkThumb") val strDrinkThumb: String?,
    @SerializedName("strCategory") val strCategory: String?,
    @SerializedName("strInstructions") val strInstructions: String?,

    // The API is weird and hardcodes 15 ingredients instead of using a list
    @SerializedName("strIngredient1") val strIngredient1: String?,
    @SerializedName("strIngredient2") val strIngredient2: String?,
    @SerializedName("strIngredient3") val strIngredient3: String?,
    @SerializedName("strIngredient4") val strIngredient4: String?,
    @SerializedName("strIngredient5") val strIngredient5: String?,
    @SerializedName("strIngredient6") val strIngredient6: String?,
    @SerializedName("strMeasure1") val strMeasure1: String?,
    @SerializedName("strMeasure2") val strMeasure2: String?,
    @SerializedName("strMeasure3") val strMeasure3: String?,
    @SerializedName("strMeasure4") val strMeasure4: String?,
    @SerializedName("strMeasure5") val strMeasure5: String?,
    @SerializedName("strMeasure6") val strMeasure6: String?
) {
    // Helper function to convert this messy API object into our clean UI model
    fun toCocktail(): Cocktail {
        // Combine measurements and ingredients, filtering out nulls
        val ingredientsList = listOfNotNull(
            combineIngredient(strMeasure1, strIngredient1),
            combineIngredient(strMeasure2, strIngredient2),
            combineIngredient(strMeasure3, strIngredient3),
            combineIngredient(strMeasure4, strIngredient4),
            combineIngredient(strMeasure5, strIngredient5),
            combineIngredient(strMeasure6, strIngredient6)
        )

        return Cocktail(
            id = idDrink,
            name = strDrink ?: "Unknown",
            imageUrl = strDrinkThumb ?: "",
            category = strCategory ?: "Other",
            ingredients = ingredientsList,
            instructions = strInstructions ?: "No instructions available."
        )
    }

    private fun combineIngredient(measure: String?, ingredient: String?): String? {
        if (ingredient.isNullOrBlank()) return null
        val safeMeasure = if (measure.isNullOrBlank()) "" else "$measure "
        return "$safeMeasure$ingredient".trim()
    }
}