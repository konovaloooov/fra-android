package ru.konovaloooov.fra.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import ru.konovaloooov.fra.presentation.components.ErrorState
import ru.konovaloooov.fra.presentation.components.LoadingState
import ru.konovaloooov.fra.presentation.model.ProfileUiEvent
import ru.konovaloooov.fra.presentation.model.ProfileUiState
import ru.konovaloooov.fra.presentation.viewmodel.ProfileViewModel
import ru.konovaloooov.fra.ui.theme.FraHomeBackground

@Composable
fun ProfileScreen(viewModel: ProfileViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val isLoggingOut by viewModel.isLoggingOut.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    var showLogoutConfirmation by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is ProfileUiEvent.Error -> snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(FraHomeBackground)) {
        when (val state = uiState) {
            ProfileUiState.Loading -> LoadingState()
            ProfileUiState.Empty, is ProfileUiState.Content -> ProfileFormContent(
                state = formState,
                onGenderChanged = viewModel::onGenderChanged,
                onAgeChanged = viewModel::onAgeChanged,
                onHeightChanged = viewModel::onHeightChanged,
                onWeightChanged = viewModel::onWeightChanged,
                onActivityLevelChanged = viewModel::onActivityLevelChanged,
                onGoalChanged = viewModel::onGoalChanged,
                onTargetCaloriesChanged = viewModel::onTargetCaloriesChanged,
                onTargetProteinsChanged = viewModel::onTargetProteinsChanged,
                onTargetFatsChanged = viewModel::onTargetFatsChanged,
                onTargetCarbsChanged = viewModel::onTargetCarbsChanged,
                onCalculateTarget = viewModel::onCalculateTargetClicked,
                onSave = viewModel::saveProfile,
                isLoggingOut = isLoggingOut,
                onLogout = { showLogoutConfirmation = true },
            )
            is ProfileUiState.Error -> ErrorState(message = state.message)
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }

    if (showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = {
                if (!isLoggingOut) showLogoutConfirmation = false
            },
            title = { Text("Выйти из аккаунта?") },
            text = {
                Text("Локальные данные профиля и дневника будут удалены с устройства.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirmation = false
                        viewModel.logout()
                    },
                    enabled = !isLoggingOut,
                ) {
                    Text("Выйти")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutConfirmation = false },
                    enabled = !isLoggingOut,
                ) {
                    Text("Отмена")
                }
            },
        )
    }
}
