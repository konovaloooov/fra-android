package ru.konovaloooov.fra.presentation.model
import ru.konovaloooov.fra.domain.model.Restaurant

data class RestaurantsUiState(
    val restaurants: List<Restaurant> = emptyList(),
)
