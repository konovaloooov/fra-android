package ru.konovaloooov.fra.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.konovaloooov.fra.domain.model.ActivityLevel
import ru.konovaloooov.fra.domain.model.Gender
import ru.konovaloooov.fra.domain.model.Nutrients
import ru.konovaloooov.fra.domain.model.NutritionGoal
import ru.konovaloooov.fra.domain.model.NutritionProfile
import ru.konovaloooov.fra.domain.usecase.ObserveNutritionProfileUseCase
import ru.konovaloooov.fra.domain.usecase.SaveNutritionProfileUseCase
import ru.konovaloooov.fra.presentation.model.ProfileFormState
import ru.konovaloooov.fra.presentation.model.ProfileUiEvent
import ru.konovaloooov.fra.presentation.model.ProfileUiState
import ru.konovaloooov.fra.presentation.model.ProfileValidationErrors
import javax.inject.Inject
import kotlin.math.round

@HiltViewModel
class ProfileViewModel @Inject constructor(
    observeNutritionProfileUseCase: ObserveNutritionProfileUseCase,
    private val saveNutritionProfileUseCase: SaveNutritionProfileUseCase,
) : ViewModel() {
    private val _events = MutableSharedFlow<ProfileUiEvent>()
    val events = _events.asSharedFlow()
    private val _formState = MutableStateFlow(ProfileFormState())
    val formState = _formState.asStateFlow()
    private var isFormInitialized = false

    val uiState: StateFlow<ProfileUiState> = observeNutritionProfileUseCase()
        .onEach(::initializeForm)
        .map { profile -> if (profile == null) ProfileUiState.Empty else ProfileUiState.Content(profile) }
        .catch { emit(ProfileUiState.Error("Не удалось загрузить профиль")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ProfileUiState.Loading)

    fun onGenderChanged(gender: Gender) {
        _formState.update { it.copy(gender = gender) }
    }

    fun onAgeChanged(age: String) {
        _formState.update {
            it.copy(age = age, validationErrors = it.validationErrors.copy(age = null))
        }
    }

    fun onHeightChanged(height: String) {
        _formState.update {
            it.copy(height = height, validationErrors = it.validationErrors.copy(height = null))
        }
    }

    fun onWeightChanged(weight: String) {
        _formState.update {
            it.copy(weight = weight, validationErrors = it.validationErrors.copy(weight = null))
        }
    }

    fun onActivityLevelChanged(activityLevel: ActivityLevel) {
        _formState.update { it.copy(activityLevel = activityLevel) }
    }

    fun onGoalChanged(goal: NutritionGoal) {
        _formState.update { it.copy(goal = goal) }
    }

    fun saveProfile() {
        val form = _formState.value
        if (form.isSaving) return

        val age = form.age.trim().toIntOrNull()
        val height = form.height.trim().toIntOrNull()
        val weight = form.weight.trim().replace(',', '.').toDoubleOrNull()
        val errors = ProfileValidationErrors(
            age = when {
                form.age.isBlank() -> "Введите возраст"
                age == null || age !in MIN_AGE..MAX_AGE ->
                    "Допустимый возраст: $MIN_AGE–$MAX_AGE лет"
                else -> null
            },
            height = when {
                form.height.isBlank() -> "Введите рост"
                height == null || height !in MIN_HEIGHT..MAX_HEIGHT ->
                    "Допустимый рост: $MIN_HEIGHT–$MAX_HEIGHT см"
                else -> null
            },
            weight = when {
                form.weight.isBlank() -> "Введите вес"
                weight == null || weight !in MIN_WEIGHT..MAX_WEIGHT ->
                    "Допустимый вес: ${MIN_WEIGHT.toInt()}–${MAX_WEIGHT.toInt()} кг"
                else -> null
            },
        )
        if (errors.hasErrors() || age == null || height == null || weight == null) {
            _formState.update { it.copy(validationErrors = errors) }
            return
        }

        val profile = NutritionProfile(
            gender = form.gender,
            age = age,
            height = height,
            weight = weight,
            activityLevel = form.activityLevel,
            goal = form.goal,
            dailyTarget = calculateTemporaryDailyTarget(
                gender = form.gender,
                age = age,
                height = height,
                weight = weight,
                activityLevel = form.activityLevel,
                goal = form.goal,
            ),
        )
        _formState.update { it.copy(isSaving = true, validationErrors = errors) }
        viewModelScope.launch {
            try {
                saveNutritionProfileUseCase(profile)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                _events.emit(ProfileUiEvent.Error("Не удалось сохранить профиль"))
            } finally {
                _formState.update { it.copy(isSaving = false) }
            }
        }
    }

    private fun initializeForm(profile: NutritionProfile?) {
        if (isFormInitialized) return
        isFormInitialized = true
        if (profile == null) return

        _formState.value = ProfileFormState(
            gender = profile.gender,
            age = profile.age.toString(),
            height = profile.height.toString(),
            weight = profile.weight.toString(),
            activityLevel = profile.activityLevel,
            goal = profile.goal,
        )
    }

    private fun calculateTemporaryDailyTarget(
        gender: Gender,
        age: Int,
        height: Int,
        weight: Double,
        activityLevel: ActivityLevel,
        goal: NutritionGoal,
    ): Nutrients {
        val basalCalories = 10 * weight + 6.25 * height - 5 * age + when (gender) {
            Gender.MALE -> 5
            Gender.FEMALE -> -161
        }
        val activityMultiplier = when (activityLevel) {
            ActivityLevel.LOW -> 1.2
            ActivityLevel.MEDIUM -> 1.55
            ActivityLevel.HIGH -> 1.725
        }
        val goalAdjustment = when (goal) {
            NutritionGoal.LOSE_WEIGHT -> -300.0
            NutritionGoal.MAINTAIN_WEIGHT -> 0.0
            NutritionGoal.GAIN_WEIGHT -> 300.0
        }
        val calories = (basalCalories * activityMultiplier + goalAdjustment).coerceAtLeast(1_200.0)
        val proteins = weight * 1.6
        val fats = weight * 0.8
        val carbs = ((calories - proteins * 4 - fats * 9) / 4).coerceAtLeast(0.0)
        return Nutrients(
            calories = calories.roundToOneDecimal(),
            proteins = proteins.roundToOneDecimal(),
            fats = fats.roundToOneDecimal(),
            carbs = carbs.roundToOneDecimal(),
        )
    }

    private fun ProfileValidationErrors.hasErrors(): Boolean =
        age != null || height != null || weight != null

    private fun Double.roundToOneDecimal(): Double = round(this * 10) / 10

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val MIN_AGE = 14
        const val MAX_AGE = 100
        const val MIN_HEIGHT = 120
        const val MAX_HEIGHT = 230
        const val MIN_WEIGHT = 30.0
        const val MAX_WEIGHT = 300.0
    }
}
