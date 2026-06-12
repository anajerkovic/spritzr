package com.jerkovic.spritzr.data.model

import androidx.compose.runtime.Immutable


data class Cocktail(
    val id: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val category: String = "",
    val ingredients: List<String> = emptyList(),
    val instructions: String = ""
)