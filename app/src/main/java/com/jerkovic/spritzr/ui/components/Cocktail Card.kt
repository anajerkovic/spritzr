package com.jerkovic.spritzr.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.jerkovic.spritzr.data.model.Cocktail
import com.jerkovic.spritzr.ui.theme.CardBackground
import com.jerkovic.spritzr.ui.theme.Dimens
import com.jerkovic.spritzr.ui.theme.TextPrimary
import com.jerkovic.spritzr.ui.theme.TextSecondary

@Composable
fun CocktailCard(
    cocktail: Cocktail,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .width(160.dp)
            .clip(RoundedCornerShape(Dimens.CornerRadiusMedium))
            .background(CardBackground)
            .clickable { onClick() }
            .padding(bottom = Dimens.PaddingSmall)
    ) {
        Box(
            modifier = Modifier
                .height(120.dp)
                .fillMaxWidth()
        ) {
            AsyncImage(
                model = cocktail.imageUrl,
                contentDescription = cocktail.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Floating Heart Icon
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Color.Red else Color.White, // Turns red when favorited!
                    modifier = Modifier.clickable { onFavoriteClick() }
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.PaddingSmall))

        Text(
            text = cocktail.name,
            color = TextPrimary,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = Dimens.PaddingSmall),
            maxLines = 1
        )

        Text(
            text = "Click here for details...",
            color = TextSecondary,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = Dimens.PaddingSmall)
        )
    }
}