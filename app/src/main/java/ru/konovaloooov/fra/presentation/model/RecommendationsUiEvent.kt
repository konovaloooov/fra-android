package ru.konovaloooov.fra.presentation.model

sealed interface RecommendationsUiEvent {
    data class DishAdded(
        val dishName: String,
    ) : RecommendationsUiEvent

    data class Error(
        val message: String,
    ) : RecommendationsUiEvent
}
