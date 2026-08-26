package ru.konovaloooov.fra.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.konovaloooov.fra.domain.model.ActivityLevel
import ru.konovaloooov.fra.domain.model.Gender
import ru.konovaloooov.fra.domain.model.Nutrients
import ru.konovaloooov.fra.domain.model.NutritionGoal
import ru.konovaloooov.fra.domain.model.NutritionProfile
import ru.konovaloooov.fra.domain.usecase.ObserveNutritionProfileUseCase
import ru.konovaloooov.fra.domain.usecase.SaveNutritionProfileUseCase
import ru.konovaloooov.fra.presentation.model.ProfileUiEvent
import ru.konovaloooov.fra.presentation.model.ProfileUiState
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    observeNutritionProfileUseCase: ObserveNutritionProfileUseCase,
    private val saveNutritionProfileUseCase: SaveNutritionProfileUseCase,
) : ViewModel() {
    private val _events = MutableSharedFlow<ProfileUiEvent>()
    val events = _events.asSharedFlow()

    val uiState: StateFlow<ProfileUiState> = observeNutritionProfileUseCase()
        .map { profile -> if (profile == null) ProfileUiState.Empty else ProfileUiState.Content(profile) }
        .catch { emit(ProfileUiState.Error("Не удалось загрузить профиль")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ProfileUiState.Loading)

    fun createDemoProfile() {
        val profile = NutritionProfile(
            gender = Gender.MALE, age = 25, height = 180, weight = 75.0,
            activityLevel = ActivityLevel.MEDIUM, goal = NutritionGoal.MAINTAIN_WEIGHT,
            dailyTarget = Nutrients(2_200.0, 130.0, 75.0, 260.0),
        )
        viewModelScope.launch {
            try {
                saveNutritionProfileUseCase(profile)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                _events.emit(ProfileUiEvent.Error("Не удалось сохранить профиль"))
            }
        }
    }

    private companion object { const val STOP_TIMEOUT_MILLIS = 5_000L }
}
