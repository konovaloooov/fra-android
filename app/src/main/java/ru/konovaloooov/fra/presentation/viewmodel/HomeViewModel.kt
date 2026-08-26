package ru.konovaloooov.fra.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import ru.konovaloooov.fra.domain.usecase.CalculateDailySummaryUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveNutritionProfileUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveTodayDiaryEntriesUseCase
import ru.konovaloooov.fra.presentation.model.HomeUiState
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeNutritionProfileUseCase: ObserveNutritionProfileUseCase,
    observeTodayDiaryEntriesUseCase: ObserveTodayDiaryEntriesUseCase,
    private val calculateDailySummaryUseCase: CalculateDailySummaryUseCase,
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> = combine(
        observeNutritionProfileUseCase(), observeTodayDiaryEntriesUseCase(),
    ) { profile, entries ->
        if (profile == null) HomeUiState.NoProfile
        else HomeUiState.Content(calculateDailySummaryUseCase(profile.dailyTarget, entries))
    }
        .catch { emit(HomeUiState.Error("Не удалось загрузить главную страницу")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), HomeUiState.Loading)

    private companion object { const val STOP_TIMEOUT_MILLIS = 5_000L }
}
