package ru.konovaloooov.fra.presentation.model

import ru.konovaloooov.fra.domain.model.DailySummary

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data object NoProfile : HomeUiState
    data class Content(val dailySummary: DailySummary) : HomeUiState
    data class Error(val message: String) : HomeUiState
}
