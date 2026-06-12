package com.jerkovic.spritzr.ui.screens.detail


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.jerkovic.spritzr.ui.components.SpritzrButton
import com.jerkovic.spritzr.ui.components.SpritzrTopBar
import com.jerkovic.spritzr.ui.theme.AppBackground
import com.jerkovic.spritzr.ui.theme.CardBackground
import com.jerkovic.spritzr.ui.theme.Dimens
import com.jerkovic.spritzr.ui.theme.InputBackground
import com.jerkovic.spritzr.ui.theme.PrimaryButton
import com.jerkovic.spritzr.ui.theme.TextPrimary
import com.jerkovic.spritzr.ui.theme.TextSecondary

@Composable
fun DetailScreen(
    cocktailId: String,
    viewModel: DetailViewModel = viewModel(),
    onBackClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var comment by remember(uiState.comment) { mutableStateOf(uiState.comment) }
    // Load the cocktail data when the screen is first launched
    LaunchedEffect(cocktailId) {
        viewModel.loadCocktail(cocktailId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 100.dp) // Keep it above the floating bottom bar
    ) {
        SpritzrTopBar(onLogoutClick = onLogoutClick, onBackClick = onBackClick)

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(50.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryButton)
            }
        } else if (uiState.error != null || uiState.cocktail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(50.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = uiState.error ?: "Unknown error", color = TextPrimary)
            }
        } else {
            val cocktail = uiState.cocktail!!

            // Title
            Text(
                text = cocktail.name,
                color = TextPrimary,
                // Swap displayLarge for titleLarge, and bump the size up to 32sp
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 32.sp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dimens.PaddingLarge), // Increased padding to give it breathing room
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            // Large Image
            AsyncImage(
                model = cocktail.imageUrl,
                contentDescription = cocktail.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .padding(horizontal = Dimens.PaddingMedium)
                    .clip(RoundedCornerShape(Dimens.CornerRadiusLarge))
            )

            Spacer(modifier = Modifier.height(Dimens.PaddingLarge))

            // Details Card (Ingredients & Instructions)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.PaddingMedium)
                    .clip(RoundedCornerShape(Dimens.CornerRadiusLarge))
                    .background(CardBackground)
                    .padding(Dimens.PaddingLarge)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = Dimens.PaddingMedium),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ingredients",
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleLarge
                    )

                    // The Heart Icon!
                    Icon(
                        // Swap between a solid heart or an outline based on Firestore state
                        imageVector = if (uiState.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (uiState.isFavorite) "Remove from favorites" else "Add to favorites",
                        // Turn it red if it's saved!
                        tint = if (uiState.isFavorite) Color.Red else TextPrimary,
                        modifier = Modifier.clickable {
                            viewModel.toggleFavorite()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.PaddingSmall))

                // Ingredients List
                cocktail.ingredients.forEach { ingredient ->
                    Text(
                        text = "• $ingredient",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.PaddingLarge))

                // Instructions
                Text(
                    text = "Instructions",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(Dimens.PaddingSmall))

                Text(
                    text = cocktail.instructions,
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.height(Dimens.PaddingSmall))

                if (uiState.isFavorite)
                    Text(
                        text = "Comment",
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleLarge
                    )
                Spacer(modifier = Modifier.height(Dimens.PaddingSmall))

                if (uiState.isFavorite)
                    TextField(
                        value = comment,
                        onValueChange = { comment = it },
                        placeholder = {
                            Text(
                                text = "Enter comment",
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        },
                        shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = InputBackground,
                            unfocusedContainerColor = InputBackground,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()

                    )
                Spacer(modifier = Modifier.height(Dimens.PaddingSmall))

                if (uiState.isFavorite)
                    SpritzrButton(
                        text = "Save Comment",
                        onClick = { viewModel.commentFavorite(comment) }
                    )
            }
        }
    }
}