package ru.konovaloooov.fra.presentation.model

import ru.konovaloooov.fra.domain.model.DishRecommendation
import ru.konovaloooov.fra.domain.model.Restaurant

sealed interface RecommendationsUiState {
    data object Loading : RecommendationsUiState
    data object NoProfile : RecommendationsUiState
    data object RestaurantNotFound : RecommendationsUiState
    data object Empty : RecommendationsUiState
    data class Content(
        val restaurant: Restaurant,
        val recommendations: List<DishRecommendation>,
    ) : RecommendationsUiState
    data class Error(val message: String) : RecommendationsUiState
}
