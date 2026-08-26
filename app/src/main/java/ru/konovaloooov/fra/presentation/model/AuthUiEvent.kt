package ru.konovaloooov.fra.presentation.model

sealed interface AuthUiEvent {
    data class Error(
        val message: String,
    ) : AuthUiEvent
}
