package ru.konovaloooov.fra.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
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
import ru.konovaloooov.fra.domain.usecase.ObserveDishesByRestaurantUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveNutritionProfileUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveRestaurantByIdUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveTodayDiaryEntriesUseCase
import ru.konovaloooov.fra.presentation.model.RecommendationsUiEvent
import ru.konovaloooov.fra.presentation.model.RecommendationsUiState
import ru.konovaloooov.fra.presentation.ui.navigation.AppDestination
import javax.inject.Inject

@HiltViewModel
class RecommendationsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeRestaurantByIdUseCase: ObserveRestaurantByIdUseCase,
    observeDishesByRestaurantUseCase: ObserveDishesByRestaurantUseCase,
    observeNutritionProfileUseCase: ObserveNutritionProfileUseCase,
    observeTodayDiaryEntriesUseCase: ObserveTodayDiaryEntriesUseCase,
    private val addDiaryEntryUseCase: AddDiaryEntryUseCase,
    private val calculateDailySummaryUseCase: CalculateDailySummaryUseCase,
    private val getRecommendationsUseCase: GetRecommendationsUseCase,
) : ViewModel() {
    private val restaurantId: Long = checkNotNull(
        savedStateHandle[AppDestination.Recommendations.RESTAURANT_ID_ARGUMENT],
    )
    private val _events = MutableSharedFlow<RecommendationsUiEvent>()
    val events = _events.asSharedFlow()
    private val diaryEntries = observeTodayDiaryEntriesUseCase().stateIn(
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
            try {
                addDiaryEntryUseCase(
                    DiaryEntry(
                        id = 0,
                        dish = dish,
                        mealType = MealType.LUNCH,
                        portionCount = 1,
                        consumedAt = System.currentTimeMillis(),
                    ),
                )
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                _events.emit(RecommendationsUiEvent.Error("Не удалось добавить блюдо"))
                return@launch
            }
            _events.emit(RecommendationsUiEvent.DishAdded(dish.name))
        }
    }

    private companion object { const val STOP_TIMEOUT_MILLIS = 5_000L }
}
