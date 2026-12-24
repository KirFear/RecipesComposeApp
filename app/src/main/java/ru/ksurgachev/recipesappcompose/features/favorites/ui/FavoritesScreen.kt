package ru.ksurgachev.recipesappcompose.features.favorites.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import ru.ksurgachev.recipe_app_compose.R
import ru.ksurgachev.recipesappcompose.core.ui.ScreenHeader
import ru.ksurgachev.recipesappcompose.features.favorites.presentation.model.FavoritesUiState
import ru.ksurgachev.recipesappcompose.features.recipes.ui.RecipeItem
import ru.ksurgachev.recipesappcompose.ui.theme.Dimens

@Composable
fun FavoritesScreen(
    modifier: Modifier = Modifier,
    onRecipeClick: (Int) -> Unit,
    uiState: FavoritesUiState
) {
    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        ScreenHeader(
            imagePainter = (painterResource(R.drawable.img_favorites)),
            contentDescription = "Избранное",
            title = "Избранное",
        )
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.error,
                        modifier = Modifier.padding(horizontal = Dimens.paddingMain),
                        textAlign = TextAlign.Center
                    )
                }
            }
            uiState.favoriteRecipes.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .padding(Dimens.paddingMain),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Вы еще не добавили ни одного рецепта в избранное",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 16.sp,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(Dimens.paddingMain),
                    verticalArrangement = Arrangement.spacedBy(Dimens.paddingMain),
                ) {
                    items(uiState.favoriteRecipes, key = { it.id }) { item ->
                        RecipeItem(
                            recipe = item,
                            onRecipeClick = onRecipeClick,
                            modifier = Modifier
                        )
                    }
                }
            }
        }
    }
}