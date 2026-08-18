package ru.konovaloooov.fra.presentation.model

import ru.konovaloooov.fra.domain.model.DailySummary
import ru.konovaloooov.fra.domain.model.DiaryEntry

sealed interface DiaryUiState {
    data object Loading : DiaryUiState
    data class Empty(val summary: DailySummary?) : DiaryUiState
    data class Content(
        val entries: List<DiaryEntry>,
        val summary: DailySummary?,
    ) : DiaryUiState
    data class Error(val message: String) : DiaryUiState
}
