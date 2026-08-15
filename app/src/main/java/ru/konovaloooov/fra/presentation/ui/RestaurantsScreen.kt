package ru.konovaloooov.fra.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.konovaloooov.fra.presentation.viewmodel.RestaurantsViewModel

@Composable
fun RestaurantsScreen(
    onRestaurantClick: (Long) -> Unit,
    viewModel: RestaurantsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.restaurants.isEmpty()) {
        EmptyRestaurantsContent()
    } else {
        RestaurantsContent(
            restaurants = uiState.restaurants,
            onRestaurantClick = onRestaurantClick,
        )
    }
}
