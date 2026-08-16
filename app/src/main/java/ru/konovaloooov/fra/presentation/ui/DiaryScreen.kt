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
import ru.konovaloooov.fra.presentation.viewmodel.DiaryViewModel
import ru.konovaloooov.fra.ui.theme.FraHomeBackground

@Composable
fun DiaryScreen(
    viewModel: DiaryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.showDeletionMessage) {
        if (uiState.showDeletionMessage) {
            snackbarHostState.showSnackbar("Запись удалена из дневника")
            viewModel.onDeletionMessageShown()
        }
    }

    Scaffold(
        containerColor = FraHomeBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        DiaryContent(
            modifier = Modifier.padding(innerPadding),
            entries = uiState.entries,
            dailySummary = uiState.dailySummary,
            onDeleteEntry = viewModel::deleteEntry,
        )
    }
}
