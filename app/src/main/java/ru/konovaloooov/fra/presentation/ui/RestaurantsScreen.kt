package ru.konovaloooov.fra.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import ru.konovaloooov.fra.presentation.model.RestaurantsUiEvent
import ru.konovaloooov.fra.presentation.model.RestaurantsUiState
import ru.konovaloooov.fra.presentation.viewmodel.RestaurantsViewModel
import ru.konovaloooov.fra.ui.theme.FraHomeBackground

@Composable
fun RestaurantsScreen(
    onRestaurantClick: (Long) -> Unit,
    viewModel: RestaurantsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is RestaurantsUiEvent.Error -> {
                        val result = snackbarHostState.showSnackbar(
                            message = event.message,
                            actionLabel = "Повторить",
                        )
                        if (result == SnackbarResult.ActionPerformed) viewModel.retrySync()
                    }
                }
            }
        }
    }

    Scaffold(
        containerColor = FraHomeBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val contentModifier = Modifier
            .background(FraHomeBackground)
            .padding(innerPadding)
        when (val state = uiState) {
            RestaurantsUiState.Loading -> RestaurantsLoadingContent(contentModifier)
            RestaurantsUiState.Empty -> EmptyRestaurantsContent(contentModifier)
            is RestaurantsUiState.Content -> RestaurantsContent(
                modifier = contentModifier,
                restaurants = state.restaurants,
                onRestaurantClick = onRestaurantClick,
            )
            is RestaurantsUiState.Error -> RestaurantsErrorContent(
                message = state.message,
                modifier = contentModifier,
                onRetry = viewModel::retrySync,
            )
        }
    }
}
