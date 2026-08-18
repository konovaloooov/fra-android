package ru.konovaloooov.fra.presentation.model

import ru.konovaloooov.fra.domain.model.NutritionProfile

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data object Empty : ProfileUiState
    data class Content(val profile: NutritionProfile) : ProfileUiState
    data class Error(val message: String) : ProfileUiState
}
