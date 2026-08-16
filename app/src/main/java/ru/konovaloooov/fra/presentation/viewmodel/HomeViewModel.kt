package ru.konovaloooov.fra.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import ru.konovaloooov.fra.domain.usecase.CalculateDailySummaryUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveDiaryEntriesUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveNutritionProfileUseCase
import ru.konovaloooov.fra.presentation.model.HomeUiState
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeNutritionProfileUseCase: ObserveNutritionProfileUseCase,
    observeDiaryEntriesUseCase: ObserveDiaryEntriesUseCase,
    private val calculateDailySummaryUseCase: CalculateDailySummaryUseCase,
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> = combine(
        observeNutritionProfileUseCase(),
        observeDiaryEntriesUseCase(),
    ) { profile, entries ->
        HomeUiState(profile?.let { calculateDailySummaryUseCase(it.dailyTarget, entries) })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = HomeUiState(),
    )

    private companion object { const val STOP_TIMEOUT_MILLIS = 5_000L }
}
