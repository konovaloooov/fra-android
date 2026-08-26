package ru.konovaloooov.fra.presentation.model

sealed interface DiaryUiEvent {
    data object EntryDeleted : DiaryUiEvent

    data class Error(
        val message: String,
    ) : DiaryUiEvent
}
