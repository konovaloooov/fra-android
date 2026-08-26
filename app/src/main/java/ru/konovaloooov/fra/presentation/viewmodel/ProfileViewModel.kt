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
import ru.konovaloooov.fra.domain.usecase.CalculateDailyTargetUseCase
import ru.konovaloooov.fra.domain.usecase.LogoutAndClearLocalDataUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveNutritionProfileUseCase
import ru.konovaloooov.fra.domain.usecase.SaveNutritionProfileUseCase
import ru.konovaloooov.fra.presentation.model.ProfileFormState
import ru.konovaloooov.fra.presentation.model.ProfileUiEvent
import ru.konovaloooov.fra.presentation.model.ProfileUiState
import ru.konovaloooov.fra.presentation.model.ProfileValidationErrors
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class ProfileViewModel @Inject constructor(
    observeNutritionProfileUseCase: ObserveNutritionProfileUseCase,
    private val saveNutritionProfileUseCase: SaveNutritionProfileUseCase,
    private val calculateDailyTargetUseCase: CalculateDailyTargetUseCase,
    private val logoutAndClearLocalDataUseCase: LogoutAndClearLocalDataUseCase,
) : ViewModel() {
    private val _events = MutableSharedFlow<ProfileUiEvent>()
    val events = _events.asSharedFlow()
    private val _formState = MutableStateFlow(ProfileFormState())
    val formState = _formState.asStateFlow()
    private val _isLoggingOut = MutableStateFlow(false)
    val isLoggingOut = _isLoggingOut.asStateFlow()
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

    fun onTargetCaloriesChanged(targetCalories: String) {
        _formState.update {
            it.copy(
                targetCalories = targetCalories,
                validationErrors = it.validationErrors.copy(targetCalories = null),
            )
        }
    }

    fun onTargetProteinsChanged(targetProteins: String) {
        _formState.update {
            it.copy(
                targetProteins = targetProteins,
                validationErrors = it.validationErrors.copy(targetProteins = null),
            )
        }
    }

    fun onTargetFatsChanged(targetFats: String) {
        _formState.update {
            it.copy(
                targetFats = targetFats,
                validationErrors = it.validationErrors.copy(targetFats = null),
            )
        }
    }

    fun onTargetCarbsChanged(targetCarbs: String) {
        _formState.update {
            it.copy(
                targetCarbs = targetCarbs,
                validationErrors = it.validationErrors.copy(targetCarbs = null),
            )
        }
    }

    fun onCalculateTargetClicked() {
        val form = _formState.value
        if (form.isSaving || _isLoggingOut.value) return

        val (inputs, errors) = validateProfileInputs(form)
        if (inputs == null) {
            _formState.update { it.copy(validationErrors = errors) }
            return
        }

        val target = calculateDailyTargetUseCase(
            gender = form.gender,
            age = inputs.age,
            height = inputs.height,
            weight = inputs.weight,
            activityLevel = form.activityLevel,
            goal = form.goal,
        )
        _formState.update {
            it.copy(
                targetCalories = target.calories.toEditableTarget(),
                targetProteins = target.proteins.toEditableTarget(),
                targetFats = target.fats.toEditableTarget(),
                targetCarbs = target.carbs.toEditableTarget(),
                validationErrors = errors.copy(
                    targetCalories = null,
                    targetProteins = null,
                    targetFats = null,
                    targetCarbs = null,
                ),
            )
        }
    }

    fun saveProfile() {
        val form = _formState.value
        if (form.isSaving || _isLoggingOut.value) return

        val (inputs, profileErrors) = validateProfileInputs(form)
        val targetCalories = form.targetCalories.trim().toIntOrNull()
        val targetProteins = form.targetProteins.trim().toIntOrNull()
        val targetFats = form.targetFats.trim().toIntOrNull()
        val targetCarbs = form.targetCarbs.trim().toIntOrNull()
        val errors = profileErrors.copy(
            targetCalories = targetError(
                value = targetCalories,
                rawValue = form.targetCalories,
                range = MIN_TARGET_CALORIES..MAX_TARGET_CALORIES,
                emptyMessage = "Введите калорийность",
                rangeMessage = "Допустимо: $MIN_TARGET_CALORIES–$MAX_TARGET_CALORIES ккал",
            ),
            targetProteins = targetError(
                value = targetProteins,
                rawValue = form.targetProteins,
                range = MIN_TARGET_PROTEINS..MAX_TARGET_PROTEINS,
                emptyMessage = "Введите количество белков",
                rangeMessage = "Допустимо: $MIN_TARGET_PROTEINS–$MAX_TARGET_PROTEINS г",
            ),
            targetFats = targetError(
                value = targetFats,
                rawValue = form.targetFats,
                range = MIN_TARGET_FATS..MAX_TARGET_FATS,
                emptyMessage = "Введите количество жиров",
                rangeMessage = "Допустимо: $MIN_TARGET_FATS–$MAX_TARGET_FATS г",
            ),
            targetCarbs = targetError(
                value = targetCarbs,
                rawValue = form.targetCarbs,
                range = MIN_TARGET_CARBS..MAX_TARGET_CARBS,
                emptyMessage = "Введите количество углеводов",
                rangeMessage = "Допустимо: $MIN_TARGET_CARBS–$MAX_TARGET_CARBS г",
            ),
        )
        if (
            errors.hasErrors() || inputs == null || targetCalories == null ||
            targetProteins == null || targetFats == null || targetCarbs == null
        ) {
            _formState.update { it.copy(validationErrors = errors) }
            return
        }

        val profile = NutritionProfile(
            gender = form.gender,
            age = inputs.age,
            height = inputs.height,
            weight = inputs.weight,
            activityLevel = form.activityLevel,
            goal = form.goal,
            dailyTarget = Nutrients(
                calories = targetCalories.toDouble(),
                proteins = targetProteins.toDouble(),
                fats = targetFats.toDouble(),
                carbs = targetCarbs.toDouble(),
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

    fun logout() {
        if (_isLoggingOut.value || _formState.value.isSaving) return

        _isLoggingOut.value = true
        viewModelScope.launch {
            try {
                logoutAndClearLocalDataUseCase()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _events.emit(ProfileUiEvent.Error("Не удалось выйти из аккаунта"))
            } finally {
                _isLoggingOut.value = false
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
            targetCalories = profile.dailyTarget.calories.toEditableTarget(),
            targetProteins = profile.dailyTarget.proteins.toEditableTarget(),
            targetFats = profile.dailyTarget.fats.toEditableTarget(),
            targetCarbs = profile.dailyTarget.carbs.toEditableTarget(),
        )
    }

    private fun validateProfileInputs(
        form: ProfileFormState,
    ): Pair<ValidatedProfileInputs?, ProfileValidationErrors> {
        val age = form.age.trim().toIntOrNull()
        val height = form.height.trim().toIntOrNull()
        val weight = form.weight.trim().replace(',', '.').toDoubleOrNull()
        val errors = form.validationErrors.copy(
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
        val inputs = if (
            errors.age == null && errors.height == null && errors.weight == null &&
            age != null && height != null && weight != null
        ) {
            ValidatedProfileInputs(
                age = age,
                height = height,
                weight = weight,
            )
        } else {
            null
        }
        return inputs to errors
    }

    private fun targetError(
        value: Int?,
        rawValue: String,
        range: IntRange,
        emptyMessage: String,
        rangeMessage: String,
    ): String? = when {
        rawValue.isBlank() -> emptyMessage
        value == null || value !in range -> rangeMessage
        else -> null
    }

    private fun ProfileValidationErrors.hasErrors(): Boolean =
        age != null || height != null || weight != null ||
            targetCalories != null || targetProteins != null ||
            targetFats != null || targetCarbs != null

    private fun Double.toEditableTarget(): String = roundToInt().toString()

    private data class ValidatedProfileInputs(
        val age: Int,
        val height: Int,
        val weight: Double,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val MIN_AGE = 14
        const val MAX_AGE = 100
        const val MIN_HEIGHT = 120
        const val MAX_HEIGHT = 230
        const val MIN_WEIGHT = 30.0
        const val MAX_WEIGHT = 300.0
        const val MIN_TARGET_CALORIES = 800
        const val MAX_TARGET_CALORIES = 6_000
        const val MIN_TARGET_PROTEINS = 0
        const val MAX_TARGET_PROTEINS = 400
        const val MIN_TARGET_FATS = 0
        const val MAX_TARGET_FATS = 300
        const val MIN_TARGET_CARBS = 0
        const val MAX_TARGET_CARBS = 800
    }
}
