package ru.ksurgachev.recipesappcompose.features.details.presentation.model

import ru.ksurgachev.recipesappcompose.features.recipes.presentation.model.IngredientUiModel
import ru.ksurgachev.recipesappcompose.features.recipes.presentation.model.RecipeUiModel
import kotlin.math.roundToInt

const val BASIC_PORTIONS = 4

data class RecipeDetailsUiState(
    val recipe: RecipeUiModel? = null,
    val isFavorite: Boolean = false,
    val currentPortions: Int = BASIC_PORTIONS,
    val isLoading: Boolean = true,
    val error: String? = null,
) {
    val scaledIngredients: List<IngredientUiModel>
        get() = recipe?.ingredients?.map { ingredient ->
            val multiplier = currentPortions.toDouble() / BASIC_PORTIONS
            ingredient.quantity.toDoubleOrNull()?.let { quantity ->
                ingredient.copy(quantity = getNewQuantity(quantity, multiplier))
            } ?: ingredient
        } ?: emptyList()

    private fun getNewQuantity(quantity: Double, multiplier: Double): String {
        val raw = quantity * multiplier
        val newQuantity = if (raw < 0.25) {
            raw  // точное значение
        } else {
            (raw * 4).roundToInt() / 4.0  // округление до 0.25
        }.toBigDecimal().stripTrailingZeros().toPlainString()

        return newQuantity
    }
}
