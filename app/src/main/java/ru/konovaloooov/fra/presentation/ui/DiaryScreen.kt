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
import ru.konovaloooov.fra.presentation.components.ErrorState
import ru.konovaloooov.fra.presentation.components.LoadingState
import ru.konovaloooov.fra.presentation.model.DiaryUiState
import ru.konovaloooov.fra.presentation.viewmodel.DiaryViewModel
import ru.konovaloooov.fra.ui.theme.FraHomeBackground

@Composable
fun DiaryScreen(viewModel: DiaryViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val showDeletionMessage by viewModel.showDeletionMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(showDeletionMessage) {
        if (showDeletionMessage) {
            snackbarHostState.showSnackbar("Запись удалена из дневника")
            viewModel.onDeletionMessageShown()
        }
    }

    Scaffold(
        containerColor = FraHomeBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        when (val state = uiState) {
            DiaryUiState.Loading -> LoadingState(Modifier.padding(innerPadding))
            is DiaryUiState.Empty -> DiaryContent(
                modifier = Modifier.padding(innerPadding),
                entries = emptyList(),
                dailySummary = state.summary,
                onDeleteEntry = viewModel::deleteEntry,
            )
            is DiaryUiState.Content -> DiaryContent(
                modifier = Modifier.padding(innerPadding),
                entries = state.entries,
                dailySummary = state.summary,
                onDeleteEntry = viewModel::deleteEntry,
            )
            is DiaryUiState.Error -> ErrorState(state.message, Modifier.padding(innerPadding))
        }
    }
}
