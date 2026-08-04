package ru.konovaloooov.fra.presentation.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.konovaloooov.fra.domain.model.ActivityLevel
import ru.konovaloooov.fra.domain.model.Gender
import ru.konovaloooov.fra.domain.model.Nutrients
import ru.konovaloooov.fra.domain.model.NutritionGoal
import ru.konovaloooov.fra.domain.model.NutritionProfile
import ru.konovaloooov.fra.domain.usecase.GetNutritionProfileUseCase
import ru.konovaloooov.fra.domain.usecase.SaveNutritionProfileUseCase
import ru.konovaloooov.fra.presentation.model.ProfileUiState
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getNutritionProfileUseCase: GetNutritionProfileUseCase,
    private val saveNutritionProfileUseCase: SaveNutritionProfileUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ProfileUiState(),
    )

    val uiState: StateFlow<ProfileUiState> =
        _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun createDemoProfile() {
        val profile = NutritionProfile(
            gender = Gender.MALE,
            age = 25,
            height = 180,
            weight = 75.0,
            activityLevel = ActivityLevel.MEDIUM,
            goal = NutritionGoal.MAINTAIN_WEIGHT,
            dailyTarget = Nutrients(
                calories = 2_200.0,
                proteins = 130.0,
                fats = 75.0,
                carbs = 260.0,
            ),
        )

        saveNutritionProfileUseCase(profile)
        loadProfile()
    }

    private fun loadProfile() {
        _uiState.value = ProfileUiState(
            profile = getNutritionProfileUseCase(),
        )
    }
}