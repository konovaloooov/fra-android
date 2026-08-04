package ru.konovaloooov.fra.presentation.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.konovaloooov.fra.domain.usecase.CalculateDailySummaryUseCase
import ru.konovaloooov.fra.domain.usecase.GetDiaryEntriesUseCase
import ru.konovaloooov.fra.domain.usecase.GetNutritionProfileUseCase
import ru.konovaloooov.fra.presentation.model.HomeUiState
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getNutritionProfileUseCase: GetNutritionProfileUseCase,
    private val getDiaryEntriesUseCase: GetDiaryEntriesUseCase,
    private val calculateDailySummaryUseCase: CalculateDailySummaryUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(),
    )

    val uiState: StateFlow<HomeUiState> =
        _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val profile = getNutritionProfileUseCase()

        if (profile == null) {
            _uiState.value = HomeUiState(
                dailySummary = null,
            )
            return
        }

        val entries = getDiaryEntriesUseCase()

        _uiState.value = HomeUiState(
            dailySummary = calculateDailySummaryUseCase(
                target = profile.dailyTarget,
                entries = entries,
            ),
        )
    }
}