package com.jerkovic.spritzr.ui.screens.home

// --- THESE WERE THE MISSING IMPORTS ---
// --------------------------------------

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jerkovic.spritzr.ui.components.CocktailCard
import com.jerkovic.spritzr.ui.components.SpritzrTopBar
import com.jerkovic.spritzr.ui.theme.AppBackground
import com.jerkovic.spritzr.ui.theme.CardBackground
import com.jerkovic.spritzr.ui.theme.Dimens
import com.jerkovic.spritzr.ui.theme.PrimaryButton
import com.jerkovic.spritzr.ui.theme.TextPrimary
import com.jerkovic.spritzr.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToDetail: (String) -> Unit,
    onLogoutClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // REAL categories that TheCocktailDB actually understands
    val categories = listOf("Cocktail", "Ordinary Drink", "Shot")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        SpritzrTopBar(onLogoutClick = onLogoutClick)

        // Search Bar (Stays pinned at the top)
        TextField(
            value = uiState.searchQuery,
            onValueChange = { viewModel.onSearchQueryChanged(it) },
            placeholder = {
                Text(
                    "Search for a perfect drink...",
                    color = Color.White.copy(alpha = 0.5f)
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color.White
                )
            },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.PaddingMedium, vertical = Dimens.PaddingSmall),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = CardBackground,
                unfocusedContainerColor = CardBackground,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
            singleLine = true
        )

        // SEARCH MODE: If search results exist, show the grid
        val currentSearchResults = uiState.searchResults
        if (currentSearchResults != null) {
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryButton)
                }
            } else if (currentSearchResults.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No drinks found matching '${uiState.searchQuery}'", color = TextSecondary)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(
                        start = Dimens.PaddingMedium,
                        end = Dimens.PaddingMedium,
                        top = Dimens.PaddingSmall,
                        bottom = 100.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.PaddingMedium),
                    verticalArrangement = Arrangement.spacedBy(Dimens.PaddingMedium),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Look mom, no double-bangs (!!)!
                    items(currentSearchResults) { cocktail ->
                        CocktailCard(
                            cocktail = cocktail,
                            isFavorite = uiState.favoriteIds.contains(cocktail.id),
                            onClick = { onNavigateToDetail(cocktail.id) },
                            onFavoriteClick = { viewModel.toggleFavorite(cocktail) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        // NORMAL MODE: Show Popular and Categories
        else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                item {
                    Text(
                        text = "Most Popular Cocktails Right Now",
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(
                            start = Dimens.PaddingMedium,
                            top = Dimens.PaddingSmall,
                            bottom = Dimens.PaddingSmall
                        )
                    )
                }

                item {
                    if (uiState.isLoading && uiState.popularCocktails.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PrimaryButton)
                        }
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = Dimens.PaddingMedium),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.PaddingMedium)
                        ) {
                            items(uiState.popularCocktails, key = { it.id }) { cocktail ->
                                CocktailCard(
                                    cocktail = cocktail,
                                    isFavorite = uiState.favoriteIds.contains(cocktail.id),
                                    onFavoriteClick = { viewModel.toggleFavorite(cocktail) },
                                    onClick = { onNavigateToDetail(cocktail.id) })
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Cocktails by Category",
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(
                            start = Dimens.PaddingMedium,
                            top = Dimens.PaddingLarge,
                            bottom = Dimens.PaddingSmall
                        )
                    )
                }

                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = Dimens.PaddingMedium),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.PaddingSmall)
                    ) {
                        items(categories) { category ->
                            val isSelected = uiState.selectedCategory == category

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(Dimens.CornerRadiusSmall))
                                    .background(
                                        if (isSelected) PrimaryButton else CardBackground
                                    )
                                    .clickable {
                                        viewModel.onCategorySelected(category)
                                    }
                                    .padding(
                                        horizontal = 16.dp,
                                        vertical = Dimens.PaddingSmall
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = category,
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (isSelected)
                                            FontWeight.Bold
                                        else
                                            FontWeight.Normal
                                    )
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.padding(bottom = Dimens.PaddingMedium)) }

                item {
                    if (uiState.isLoading && uiState.categoryCocktails.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PrimaryButton)
                        }
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = Dimens.PaddingMedium),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.PaddingMedium)
                        ) {
                            items(uiState.categoryCocktails, key = { it.id }) { cocktail ->
                                CocktailCard(
                                    cocktail = cocktail,
                                    isFavorite = uiState.favoriteIds.contains(cocktail.id),
                                    onClick = { onNavigateToDetail(cocktail.id) },
                                    onFavoriteClick = { viewModel.toggleFavorite(cocktail) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}