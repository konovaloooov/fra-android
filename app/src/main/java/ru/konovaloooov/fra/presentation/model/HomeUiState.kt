package ru.konovaloooov.fra.presentation.model
import ru.konovaloooov.fra.domain.model.DailySummary

data class HomeUiState(
    val dailySummary: DailySummary? = null,
)