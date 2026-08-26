package ru.konovaloooov.fra.presentation.model

sealed interface ProfileUiEvent {
    data class Error(
        val message: String,
    ) : ProfileUiEvent
}
