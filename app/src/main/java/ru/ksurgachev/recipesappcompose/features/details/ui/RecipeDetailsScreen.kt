package ru.ksurgachev.recipesappcompose.features.details.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.error
import coil3.request.placeholder
import ru.ksurgachev.recipe_app_compose.R
import ru.ksurgachev.recipesappcompose.core.ui.ScreenHeader
import ru.ksurgachev.recipesappcompose.features.details.presentation.model.RecipeDetailsUiState
import ru.ksurgachev.recipesappcompose.features.recipes.presentation.model.IngredientUiModel
import ru.ksurgachev.recipesappcompose.ui.theme.Dimens
import ru.ksurgachev.recipesappcompose.ui.utils.shareRecipe
import kotlin.math.roundToInt

@Composable
fun RecipeDetailsScreen(
    modifier: Modifier = Modifier,
    onFavoriteToggle: () -> Unit,
    onPortionsChange: (Int) -> Unit,
    uiState: RecipeDetailsUiState
) {
    val recipe = uiState.recipe

    when {
        uiState.isLoading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        uiState.error != null -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.error,
                    modifier = Modifier.padding(horizontal = Dimens.paddingMain),
                    textAlign = TextAlign.Center
                )
            }
        }

        recipe == null -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Recipe not found",
                    modifier = Modifier.padding(horizontal = Dimens.paddingMain),
                    textAlign = TextAlign.Center
                )
            }
        }

        else -> {
            val scaledIngredients = uiState.scaledIngredients

            val context = LocalContext.current
            val screenHeaderImage = remember(recipe.imageUrl) {
                ImageRequest.Builder(context)
                    .data(recipe.imageUrl)
                    .placeholder(R.drawable.img_placeholder)
                    .error(R.drawable.img_error)
                    .build()
            }

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .background(MaterialTheme.colorScheme.background)
            ) {
                ScreenHeader(
                    imagePainter = rememberAsyncImagePainter(
                        model = screenHeaderImage
                    ),
                    contentDescription = recipe.title,
                    title = recipe.title,
                    showFavoriteButton = true,
                    isFavorite = uiState.isFavorite,
                    onFavoriteToggle = onFavoriteToggle,
                    showShareButton = true,
                    onShareClick = { shareRecipe(context, recipe.id, recipe.title) }
                )

                Column(
                    modifier = Modifier.padding(Dimens.paddingMain),
                    verticalArrangement = Arrangement.spacedBy(Dimens.paddingSmall),
                ) {
                    Text(
                        text = "Ингредиенты".uppercase(),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.displayLarge
                    )

                    Text(
                        text = "Порции: ${uiState.currentPortions}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    PortionsSlider(
                        currentPortions = uiState.currentPortions,
                        onPortionsChange = onPortionsChange,
                    )
                }

                Column(
                    modifier = Modifier
                        .padding(Dimens.paddingMain)
                        .background(
                            MaterialTheme.colorScheme.surface,
                            RoundedCornerShape(Dimens.buttonCornerRadius)
                        )
                        .padding(Dimens.paddingMain),
                    verticalArrangement = Arrangement.spacedBy(Dimens.paddingMedium)
                ) {
                    scaledIngredients.forEachIndexed { index, ingredient ->
                        IngredientItem(ingredient)
                        if (index < scaledIngredients.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }

                Text(
                    text = "Способ приготовления".uppercase(),
                    modifier = Modifier
                        .padding(Dimens.paddingMain),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.displayLarge
                )

                Column(
                    modifier = Modifier
                        .padding(Dimens.paddingMain)
                        .background(
                            MaterialTheme.colorScheme.surface,
                            RoundedCornerShape(Dimens.buttonCornerRadius)
                        )
                        .padding(Dimens.paddingMain),
                    verticalArrangement = Arrangement.spacedBy(Dimens.paddingMedium)
                ) {
                    recipe.method.forEachIndexed { index, method ->
                        Text(
                            text = "${index + 1}. $method",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (index < recipe.method.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IngredientItem(
    ingredient: IngredientUiModel,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = ingredient.name.uppercase(),
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "${ingredient.quantity.uppercase()} ${ingredient.unitOfMeasure.uppercase()}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortionsSlider(
    currentPortions: Int,
    onPortionsChange: (Int) -> Unit
) {
    Slider(
        value = currentPortions.toFloat(),
        onValueChange = { onPortionsChange(it.roundToInt()) },
        valueRange = 1f..12f,
        track = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.sliderTrackHeight)
                    .clip(RoundedCornerShape(Dimens.sliderTrackRadius))
                    .background(color = MaterialTheme.colorScheme.tertiaryContainer)
            )
        },
        thumb = {
            Box(
                modifier = Modifier
                    .height(Dimens.sliderThumbHeight)
                    .width(Dimens.sliderThumbWidth)
                    .clip(RoundedCornerShape(Dimens.sliderThumbRadius))
                    .background(color = MaterialTheme.colorScheme.tertiary)
            )
        }
    )
}
