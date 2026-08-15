package ru.konovaloooov.fra.presentation.model
import ru.konovaloooov.fra.domain.model.DailySummary
import ru.konovaloooov.fra.domain.model.DiaryEntry

data class DiaryUiState(
    val entries: List<DiaryEntry> = emptyList(),
    val dailySummary: DailySummary? = null,
    val showDeletionMessage: Boolean = false,
)
