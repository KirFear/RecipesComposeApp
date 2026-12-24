package ru.ksurgachev.recipesappcompose.features.favorites.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ru.ksurgachev.recipesappcompose.data.repository.getRecipeById
import ru.ksurgachev.recipesappcompose.features.favorites.presentation.model.FavoritesUiState
import ru.ksurgachev.recipesappcompose.features.recipes.presentation.model.toUiModel
import ru.ksurgachev.recipesappcompose.util.FavoriteDataStoreManager

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {
    private val favoriteManager = FavoriteDataStoreManager(application)

    val uiState = favoriteManager.getFavoriteIdsFlow()
        .map { favoriteIds ->
            favoriteIds.mapNotNull { it.toIntOrNull() }
                .sorted()
                .mapNotNull { id -> getRecipeById(id)?.toUiModel() }
        }
        .flowOn(Dispatchers.IO)
        .map { favorites ->
            FavoritesUiState(
                favoriteRecipes = favorites,
                isLoading = false,
                error = null,
            )
        }
        .catch { e ->
            emit(
                FavoritesUiState(
                    isLoading = false,
                    error = e.message ?: "Не удалось загрузить избранное",
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritesUiState(isLoading = true),
        )
}
