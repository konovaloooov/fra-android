package ru.konovaloooov.fra.presentation.model

import ru.konovaloooov.fra.domain.model.Restaurant

sealed interface RestaurantsUiState {
    data object Loading : RestaurantsUiState
    data object Empty : RestaurantsUiState
    data class Content(val restaurants: List<Restaurant>) : RestaurantsUiState
    data class Error(val message: String) : RestaurantsUiState
}
