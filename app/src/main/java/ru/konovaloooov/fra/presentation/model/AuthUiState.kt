package ru.konovaloooov.fra.presentation.model

import ru.konovaloooov.fra.domain.model.AuthUser

sealed interface AuthUiState {
    data object Loading : AuthUiState

    data object Unauthenticated : AuthUiState

    data class Authenticated(
        val user: AuthUser,
    ) : AuthUiState
}
