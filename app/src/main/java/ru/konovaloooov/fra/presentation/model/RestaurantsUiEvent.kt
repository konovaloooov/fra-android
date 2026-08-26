package ru.konovaloooov.fra.presentation.model

sealed interface RestaurantsUiEvent {
    data class Error(
        val message: String,
    ) : RestaurantsUiEvent
}
