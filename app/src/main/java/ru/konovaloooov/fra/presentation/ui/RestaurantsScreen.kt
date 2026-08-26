package ru.konovaloooov.fra.presentation.ui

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
import ru.konovaloooov.fra.presentation.components.ErrorState
import ru.konovaloooov.fra.presentation.components.LoadingState
import ru.konovaloooov.fra.presentation.model.RestaurantsUiEvent
import ru.konovaloooov.fra.presentation.model.RestaurantsUiState
import ru.konovaloooov.fra.presentation.viewmodel.RestaurantsViewModel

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

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        when (val state = uiState) {
            RestaurantsUiState.Loading -> LoadingState(Modifier.padding(innerPadding))
            RestaurantsUiState.Empty -> EmptyRestaurantsContent()
            is RestaurantsUiState.Content -> RestaurantsContent(state.restaurants, onRestaurantClick)
            is RestaurantsUiState.Error -> ErrorState(
                message = state.message,
                modifier = Modifier.padding(innerPadding),
                onRetry = viewModel::retrySync,
            )
        }
    }
}
