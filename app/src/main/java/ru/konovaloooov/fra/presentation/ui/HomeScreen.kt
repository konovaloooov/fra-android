package ru.konovaloooov.fra.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.konovaloooov.fra.presentation.components.ErrorState
import ru.konovaloooov.fra.presentation.components.LoadingState
import ru.konovaloooov.fra.presentation.model.HomeUiState
import ru.konovaloooov.fra.presentation.viewmodel.HomeViewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        HomeUiState.Loading -> LoadingState()
        HomeUiState.NoProfile -> EmptyHomeContent()
        is HomeUiState.Content -> HomeContent(summary = state.dailySummary)
        is HomeUiState.Error -> ErrorState(message = state.message)
    }
}
