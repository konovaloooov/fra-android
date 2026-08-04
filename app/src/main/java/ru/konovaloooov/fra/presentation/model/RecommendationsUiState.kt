package ru.konovaloooov.fra.presentation.model
import ru.konovaloooov.fra.domain.model.DishRecommendation
import ru.konovaloooov.fra.domain.model.Restaurant

data class RecommendationsUiState(
    val restaurant: Restaurant? = null,
    val recommendations: List<DishRecommendation> = emptyList(),
    val isProfileRequired: Boolean = false,
    val lastAddedDishName: String? = null,
)