package ru.konovaloooov.fra.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.konovaloooov.fra.presentation.components.ErrorState
import ru.konovaloooov.fra.presentation.components.LoadingState
import ru.konovaloooov.fra.presentation.model.ProfileUiState
import ru.konovaloooov.fra.presentation.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(viewModel: ProfileViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        ProfileUiState.Loading -> LoadingState()
        ProfileUiState.Empty -> EmptyProfileContent(viewModel::createDemoProfile)
        is ProfileUiState.Content -> ProfileContent(profile = state.profile)
        is ProfileUiState.Error -> ErrorState(message = state.message)
    }
}
