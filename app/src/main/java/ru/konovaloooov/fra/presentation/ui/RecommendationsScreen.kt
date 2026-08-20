package ru.konovaloooov.fra.presentation.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import ru.konovaloooov.fra.presentation.components.ErrorState
import ru.konovaloooov.fra.presentation.components.LoadingState
import ru.konovaloooov.fra.presentation.model.RecommendationsUiEvent
import ru.konovaloooov.fra.presentation.model.RecommendationsUiState
import ru.konovaloooov.fra.presentation.viewmodel.RecommendationsViewModel
import ru.konovaloooov.fra.ui.theme.FraHomeBackground

@Composable
fun RecommendationsScreen(
    onBackClick: () -> Unit,
    viewModel: RecommendationsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                val message = when (event) {
                    is RecommendationsUiEvent.DishAdded ->
                        "Блюдо ${event.dishName} добавлено в дневник"
                    is RecommendationsUiEvent.Error -> event.message
                }
                snackbarHostState.showSnackbar(message)
            }
        }
    }

    Scaffold(
        containerColor = FraHomeBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        when (val state = uiState) {
            RecommendationsUiState.Loading -> LoadingState(Modifier.padding(innerPadding))
            RecommendationsUiState.RestaurantNotFound -> MessageContent(
                Modifier.padding(innerPadding), "Ресторан не найден",
                "Возможно, он больше недоступен.", onBackClick,
            )
            RecommendationsUiState.NoProfile -> MessageContent(
                Modifier.padding(innerPadding), "Профиль питания не настроен",
                "Создайте профиль", onBackClick,
            )
            RecommendationsUiState.Empty -> MessageContent(
                Modifier.padding(innerPadding), "Подходящих рекомендаций пока нет",
                "В этом ресторане пока нет блюд", onBackClick,
            )
            is RecommendationsUiState.Content -> RecommendationsContent(
                modifier = Modifier.padding(innerPadding),
                restaurantName = state.restaurant.name,
                recommendations = state.recommendations,
                onBackClick = onBackClick,
                onAddToDiary = viewModel::addToDiary,
            )
            is RecommendationsUiState.Error -> ErrorState(state.message, Modifier.padding(innerPadding))
        }
    }
}
