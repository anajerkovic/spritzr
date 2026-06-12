package com.jerkovic.spritzr.ui.screens.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jerkovic.spritzr.ui.components.CocktailCard
import com.jerkovic.spritzr.ui.components.SpritzrTopBar
import com.jerkovic.spritzr.ui.theme.AppBackground
import com.jerkovic.spritzr.ui.theme.Dimens
import com.jerkovic.spritzr.ui.theme.PrimaryButton
import com.jerkovic.spritzr.ui.theme.TextPrimary
import com.jerkovic.spritzr.ui.theme.TextSecondary

@Composable
fun FavoritesScreen(
    onCocktailClick: (String) -> Unit,
    onLogoutClick: () -> Unit,
    viewModel: FavoritesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Trigger the load function every time this screen is opened
    LaunchedEffect(Unit) {
        viewModel.loadFavorites()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        SpritzrTopBar(onLogoutClick = onLogoutClick)


        Text(
            text = "My Favorites",
            color = TextPrimary,
            // Swap displayLarge for titleLarge, and bump the size up to 32sp
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 32.sp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimens.PaddingLarge), // Increased padding to give it breathing room
            textAlign = TextAlign.Center
        )

        // Show states based on the data
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryButton)
            }
        } else if (uiState.favorites.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No favorites yet.\nGo find some tasty drinks!",
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(
                    start = Dimens.PaddingMedium,
                    end = Dimens.PaddingMedium,
                    top = Dimens.PaddingSmall,
                    bottom = 100.dp // Keeps the cards from getting stuck under the bottom nav bar
                ),
                horizontalArrangement = Arrangement.spacedBy(Dimens.PaddingMedium),
                verticalArrangement = Arrangement.spacedBy(Dimens.PaddingMedium),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.favorites) { cocktail ->
                    CocktailCard(
                        cocktail = cocktail,
                        isFavorite = true,
                        onFavoriteClick = { viewModel.removeFavorite(cocktail) },
                        onClick = { onCocktailClick(cocktail.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}