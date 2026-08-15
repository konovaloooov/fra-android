package ru.konovaloooov.fra.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.konovaloooov.fra.domain.model.DiaryEntry
import ru.konovaloooov.fra.domain.model.Dish
import ru.konovaloooov.fra.domain.model.MealType
import ru.konovaloooov.fra.domain.usecase.AddDiaryEntryUseCase
import ru.konovaloooov.fra.domain.usecase.CalculateDailySummaryUseCase
import ru.konovaloooov.fra.domain.usecase.GetDiaryEntriesUseCase
import ru.konovaloooov.fra.domain.usecase.GetDishesByRestaurantUseCase
import ru.konovaloooov.fra.domain.usecase.GetNutritionProfileUseCase
import ru.konovaloooov.fra.domain.usecase.GetRecommendationsUseCase
import ru.konovaloooov.fra.domain.usecase.GetRestaurantByIdUseCase
import ru.konovaloooov.fra.presentation.model.RecommendationsUiState
import ru.konovaloooov.fra.presentation.ui.navigation.AppDestination
import javax.inject.Inject

@HiltViewModel
class RecommendationsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRestaurantByIdUseCase: GetRestaurantByIdUseCase,
    private val getDishesByRestaurantUseCase: GetDishesByRestaurantUseCase,
    private val getNutritionProfileUseCase: GetNutritionProfileUseCase,
    private val getDiaryEntriesUseCase: GetDiaryEntriesUseCase,
    private val addDiaryEntryUseCase: AddDiaryEntryUseCase,
    private val calculateDailySummaryUseCase: CalculateDailySummaryUseCase,
    private val getRecommendationsUseCase: GetRecommendationsUseCase,
) : ViewModel() {

    private val restaurantId: Long = checkNotNull(
        savedStateHandle[
            AppDestination.Recommendations.RESTAURANT_ID_ARGUMENT
        ]
    )

    private val _uiState =
        MutableStateFlow(RecommendationsUiState())

    val uiState: StateFlow<RecommendationsUiState> =
        _uiState.asStateFlow()

    init {
        loadRecommendations()
    }

    fun addToDiary(dish: Dish) {
        val currentEntries = getDiaryEntriesUseCase()

        val nextEntryId =
            (currentEntries.maxOfOrNull { entry -> entry.id } ?: 0L) + 1L

        val entry = DiaryEntry(
            id = nextEntryId,
            dish = dish,
            mealType = MealType.LUNCH,
            portionCount = 1,
        )

        addDiaryEntryUseCase(entry)

        loadRecommendations(
            lastAddedDishName = dish.name,
        )
    }

    fun onAddedMessageShown() {
        _uiState.value = _uiState.value.copy(
            lastAddedDishName = null,
        )
    }

    private fun loadRecommendations(
        lastAddedDishName: String? = null,
    ) {
        val restaurant = getRestaurantByIdUseCase(restaurantId)
        val profile = getNutritionProfileUseCase()

        if (profile == null) {
            _uiState.value = RecommendationsUiState(
                restaurant = restaurant,
                isProfileRequired = true,
            )
            return
        }

        val entries = getDiaryEntriesUseCase()
        val dishes = getDishesByRestaurantUseCase(restaurantId)

        val dailySummary = calculateDailySummaryUseCase(
            target = profile.dailyTarget,
            entries = entries,
        )

        val recommendations = getRecommendationsUseCase(
            dishes = dishes,
            dailySummary = dailySummary,
        )

        _uiState.value = RecommendationsUiState(
            restaurant = restaurant,
            recommendations = recommendations,
            lastAddedDishName = lastAddedDishName,
        )
    }
}