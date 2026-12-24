package ru.ksurgachev.recipesappcompose.features.favorites.presentation.model

import ru.ksurgachev.recipesappcompose.features.recipes.presentation.model.RecipeUiModel

data class FavoritesUiState(
    val favoriteRecipes: List<RecipeUiModel> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)
