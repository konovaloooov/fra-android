package ru.konovaloooov.fra.presentation.model
import ru.konovaloooov.fra.domain.model.NutritionProfile

data class ProfileUiState(
    val profile: NutritionProfile? = null,
)