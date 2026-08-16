package ru.konovaloooov.fra.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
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
    private val showDeletionMessage = MutableStateFlow(false)

    val uiState: StateFlow<DiaryUiState> = combine(
        observeDiaryEntriesUseCase(), observeNutritionProfileUseCase(), showDeletionMessage,
    ) { entries, profile, isDeletionMessageShown ->
        DiaryUiState(
            entries = entries,
            dailySummary = profile?.let { calculateDailySummaryUseCase(it.dailyTarget, entries) },
            showDeletionMessage = isDeletionMessageShown,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = DiaryUiState(),
    )

    fun deleteEntry(entryId: Long) {
        viewModelScope.launch {
            deleteDiaryEntryUseCase(entryId)
            showDeletionMessage.value = true
        }
    }

    fun onDeletionMessageShown() { showDeletionMessage.value = false }

    private companion object { const val STOP_TIMEOUT_MILLIS = 5_000L }
}
