package ru.konovaloooov.fra.presentation.model

import ru.konovaloooov.fra.domain.model.ActivityLevel
import ru.konovaloooov.fra.domain.model.Gender
import ru.konovaloooov.fra.domain.model.NutritionGoal

data class ProfileFormState(
    val gender: Gender = Gender.MALE,
    val age: String = "",
    val height: String = "",
    val weight: String = "",
    val activityLevel: ActivityLevel = ActivityLevel.MEDIUM,
    val goal: NutritionGoal = NutritionGoal.MAINTAIN_WEIGHT,
    val isSaving: Boolean = false,
    val validationErrors: ProfileValidationErrors = ProfileValidationErrors(),
)

data class ProfileValidationErrors(
    val age: String? = null,
    val height: String? = null,
    val weight: String? = null,
)
