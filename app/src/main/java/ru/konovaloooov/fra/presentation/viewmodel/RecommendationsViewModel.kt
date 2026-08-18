package ru.konovaloooov.fra.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.konovaloooov.fra.domain.model.DiaryEntry
import ru.konovaloooov.fra.domain.model.Dish
import ru.konovaloooov.fra.domain.model.MealType
import ru.konovaloooov.fra.domain.usecase.AddDiaryEntryUseCase
import ru.konovaloooov.fra.domain.usecase.CalculateDailySummaryUseCase
import ru.konovaloooov.fra.domain.usecase.GetRecommendationsUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveDiaryEntriesUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveDishesByRestaurantUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveNutritionProfileUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveRestaurantByIdUseCase
import ru.konovaloooov.fra.presentation.model.RecommendationsUiState
import ru.konovaloooov.fra.presentation.ui.navigation.AppDestination
import javax.inject.Inject

@HiltViewModel
class RecommendationsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeRestaurantByIdUseCase: ObserveRestaurantByIdUseCase,
    observeDishesByRestaurantUseCase: ObserveDishesByRestaurantUseCase,
    observeNutritionProfileUseCase: ObserveNutritionProfileUseCase,
    observeDiaryEntriesUseCase: ObserveDiaryEntriesUseCase,
    private val addDiaryEntryUseCase: AddDiaryEntryUseCase,
    private val calculateDailySummaryUseCase: CalculateDailySummaryUseCase,
    private val getRecommendationsUseCase: GetRecommendationsUseCase,
) : ViewModel() {
    private val restaurantId: Long = checkNotNull(
        savedStateHandle[AppDestination.Recommendations.RESTAURANT_ID_ARGUMENT],
    )
    private val _lastAddedDishName = MutableStateFlow<String?>(null)
    val lastAddedDishName: StateFlow<String?> = _lastAddedDishName.asStateFlow()
    private val diaryEntries = observeDiaryEntriesUseCase().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList(),
    )

    val uiState: StateFlow<RecommendationsUiState> = combine(
        observeRestaurantByIdUseCase(restaurantId),
        observeDishesByRestaurantUseCase(restaurantId),
        observeNutritionProfileUseCase(),
        diaryEntries,
    ) { restaurant, dishes, profile, entries ->
        when {
            restaurant == null -> RecommendationsUiState.RestaurantNotFound
            profile == null -> RecommendationsUiState.NoProfile
            dishes.isEmpty() -> RecommendationsUiState.Empty
            else -> {
                val summary = calculateDailySummaryUseCase(profile.dailyTarget, entries)
                RecommendationsUiState.Content(
                    restaurant = restaurant,
                    recommendations = getRecommendationsUseCase(dishes, summary),
                )
            }
        }
    }
        .catch { emit(RecommendationsUiState.Error("Не удалось загрузить рекомендации")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), RecommendationsUiState.Loading)

    fun addToDiary(dish: Dish) {
        viewModelScope.launch {
            addDiaryEntryUseCase(
                DiaryEntry(id = 0, dish = dish, mealType = MealType.LUNCH, portionCount = 1),
            )
            _lastAddedDishName.value = dish.name
        }
    }

    fun onAddedMessageShown() { _lastAddedDishName.value = null }

    private companion object { const val STOP_TIMEOUT_MILLIS = 5_000L }
}
