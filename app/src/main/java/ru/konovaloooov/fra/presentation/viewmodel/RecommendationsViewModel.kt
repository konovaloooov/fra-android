package ru.konovaloooov.fra.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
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
    private val lastAddedDishName = MutableStateFlow<String?>(null)
    private val diaryEntries = observeDiaryEntriesUseCase().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList(),
    )

    val uiState: StateFlow<RecommendationsUiState> = combine(
        observeRestaurantByIdUseCase(restaurantId),
        observeDishesByRestaurantUseCase(restaurantId),
        observeNutritionProfileUseCase(),
        diaryEntries,
        lastAddedDishName,
    ) { restaurant, dishes, profile, entries, addedDishName ->
        if (profile == null) {
            RecommendationsUiState(
                restaurant = restaurant,
                isProfileRequired = true,
                lastAddedDishName = addedDishName,
            )
        } else {
            val summary = calculateDailySummaryUseCase(profile.dailyTarget, entries)
            RecommendationsUiState(
                restaurant = restaurant,
                recommendations = getRecommendationsUseCase(dishes, summary),
                lastAddedDishName = addedDishName,
            )
        }
    }.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), RecommendationsUiState(),
    )

    fun addToDiary(dish: Dish) {
        viewModelScope.launch {
            val nextEntryId = (diaryEntries.value.maxOfOrNull { it.id } ?: 0L) + 1L
            addDiaryEntryUseCase(
                DiaryEntry(nextEntryId, dish, MealType.LUNCH, portionCount = 1),
            )
            lastAddedDishName.value = dish.name
        }
    }

    fun onAddedMessageShown() { lastAddedDishName.value = null }

    private companion object { const val STOP_TIMEOUT_MILLIS = 5_000L }
}
