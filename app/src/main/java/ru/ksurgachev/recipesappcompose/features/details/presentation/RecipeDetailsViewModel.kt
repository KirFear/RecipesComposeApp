package ru.ksurgachev.recipesappcompose.features.details.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.ksurgachev.recipesappcompose.core.utils.Constants
import ru.ksurgachev.recipesappcompose.data.repository.getRecipeById
import ru.ksurgachev.recipesappcompose.features.details.presentation.model.RecipeDetailsUiState
import ru.ksurgachev.recipesappcompose.features.recipes.presentation.model.toUiModel
import ru.ksurgachev.recipesappcompose.util.FavoriteDataStoreManager

class RecipeDetailsViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(RecipeDetailsUiState())
    val uiState: StateFlow<RecipeDetailsUiState> = _uiState.asStateFlow()

    private val recipeId: Int = requireNotNull(savedStateHandle.get<Int>(Constants.KEY_RECIPE_ID))
    private val favoriteManager = FavoriteDataStoreManager(application)
    private val isFavoriteFlow = favoriteManager.isFavoriteFlow(recipeId)

    init {
        loadRecipeDetails(recipeId)
        viewModelScope.launch {
            isFavoriteFlow.collect { favorite ->
                _uiState.update { it.copy(isFavorite = favorite) }
            }
        }
    }

    private fun loadRecipeDetails(recipeId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val recipe = requireNotNull(getRecipeById(recipeId)?.toUiModel())

                _uiState.update {
                    it.copy(
                        recipe = recipe,
                        isLoading = false,
                        error = null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message + " Recipe not specified")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Unknown error")
                }
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch { favoriteManager.toggleFavorite(recipeId) }
    }

    fun updatePortions(count: Int) {
            _uiState.update { it.copy(currentPortions = count.coerceIn(1, 12)) }
    }
}
