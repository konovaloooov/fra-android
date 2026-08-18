package ru.konovaloooov.fra.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.konovaloooov.fra.presentation.components.ErrorState
import ru.konovaloooov.fra.presentation.components.LoadingState
import ru.konovaloooov.fra.presentation.model.RestaurantsUiState
import ru.konovaloooov.fra.presentation.viewmodel.RestaurantsViewModel

@Composable
fun RestaurantsScreen(
    onRestaurantClick: (Long) -> Unit,
    viewModel: RestaurantsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        RestaurantsUiState.Loading -> LoadingState()
        RestaurantsUiState.Empty -> EmptyRestaurantsContent()
        is RestaurantsUiState.Content -> RestaurantsContent(state.restaurants, onRestaurantClick)
        is RestaurantsUiState.Error -> ErrorState(message = state.message)
    }
}
