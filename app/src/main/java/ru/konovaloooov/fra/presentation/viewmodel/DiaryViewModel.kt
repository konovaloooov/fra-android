package ru.konovaloooov.fra.presentation.viewmodel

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
import ru.konovaloooov.fra.domain.usecase.CalculateDailySummaryUseCase
import ru.konovaloooov.fra.domain.usecase.DeleteDiaryEntryUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveDiaryEntriesUseCase
import ru.konovaloooov.fra.domain.usecase.ObserveNutritionProfileUseCase
import ru.konovaloooov.fra.presentation.model.DiaryUiEvent
import ru.konovaloooov.fra.presentation.model.DiaryUiState
import javax.inject.Inject

@HiltViewModel
class DiaryViewModel @Inject constructor(
    observeDiaryEntriesUseCase: ObserveDiaryEntriesUseCase,
    private val deleteDiaryEntryUseCase: DeleteDiaryEntryUseCase,
    observeNutritionProfileUseCase: ObserveNutritionProfileUseCase,
    private val calculateDailySummaryUseCase: CalculateDailySummaryUseCase,
) : ViewModel() {
    private val _events = MutableSharedFlow<DiaryUiEvent>()
    val events = _events.asSharedFlow()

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
            try {
                deleteDiaryEntryUseCase(entryId)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                _events.emit(DiaryUiEvent.Error("Не удалось удалить запись"))
                return@launch
            }
            _events.emit(DiaryUiEvent.EntryDeleted)
        }
    }

    private companion object { const val STOP_TIMEOUT_MILLIS = 5_000L }
}
