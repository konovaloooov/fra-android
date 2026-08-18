package ru.konovaloooov.fra.presentation.viewmodel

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
import ru.konovaloooov.fra.domain.usecase.CalculateDailySummaryUseCase
import ru.konovaloooov.fra.domain.usecase.DeleteDiaryEntryUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveDiaryEntriesUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveNutritionProfileUseCase
import ru.konovaloooov.fra.presentation.model.DiaryUiState
import javax.inject.Inject

@HiltViewModel
class DiaryViewModel @Inject constructor(
    observeDiaryEntriesUseCase: ObserveDiaryEntriesUseCase,
    private val deleteDiaryEntryUseCase: DeleteDiaryEntryUseCase,
    observeNutritionProfileUseCase: ObserveNutritionProfileUseCase,
    private val calculateDailySummaryUseCase: CalculateDailySummaryUseCase,
) : ViewModel() {
    private val _showDeletionMessage = MutableStateFlow(false)
    val showDeletionMessage: StateFlow<Boolean> = _showDeletionMessage.asStateFlow()

    val uiState: StateFlow<DiaryUiState> = combine(
        observeDiaryEntriesUseCase(), observeNutritionProfileUseCase(),
    ) { entries, profile ->
        val summary = profile?.let { calculateDailySummaryUseCase(it.dailyTarget, entries) }
        if (entries.isEmpty()) DiaryUiState.Empty(summary)
        else DiaryUiState.Content(entries, summary)
    }
        .catch { emit(DiaryUiState.Error("Не удалось загрузить дневник")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), DiaryUiState.Loading)

    fun deleteEntry(entryId: Long) {
        viewModelScope.launch {
            deleteDiaryEntryUseCase(entryId)
            _showDeletionMessage.value = true
        }
    }

    fun onDeletionMessageShown() { _showDeletionMessage.value = false }

    private companion object { const val STOP_TIMEOUT_MILLIS = 5_000L }
}
