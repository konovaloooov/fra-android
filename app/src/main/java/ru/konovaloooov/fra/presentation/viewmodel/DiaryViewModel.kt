package ru.konovaloooov.fra.presentation.viewmodel
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.konovaloooov.fra.domain.usecase.CalculateDailySummaryUseCase
import ru.konovaloooov.fra.domain.usecase.DeleteDiaryEntryUseCase
import ru.konovaloooov.fra.domain.usecase.GetDiaryEntriesUseCase
import ru.konovaloooov.fra.domain.usecase.GetNutritionProfileUseCase
import ru.konovaloooov.fra.presentation.model.DiaryUiState
import javax.inject.Inject

@HiltViewModel
class DiaryViewModel @Inject constructor(
    private val getDiaryEntriesUseCase: GetDiaryEntriesUseCase,
    private val deleteDiaryEntryUseCase: DeleteDiaryEntryUseCase,
    private val getNutritionProfileUseCase: GetNutritionProfileUseCase,
    private val calculateDailySummaryUseCase: CalculateDailySummaryUseCase,
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(DiaryUiState())

    val uiState: StateFlow<DiaryUiState> =
        _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val entries = getDiaryEntriesUseCase()
        val profile = getNutritionProfileUseCase()

        _uiState.value = DiaryUiState(
            entries = entries,
            dailySummary = profile?.let {
                calculateDailySummaryUseCase(
                    target = it.dailyTarget,
                    entries = entries,
                )
            },
        )
    }

    fun deleteEntry(entryId: Long) {
        deleteDiaryEntryUseCase(entryId)
        refresh()
        _uiState.value = _uiState.value.copy(
            showDeletionMessage = true,
        )
    }

    fun onDeletionMessageShown() {
        _uiState.value = _uiState.value.copy(
            showDeletionMessage = false,
        )
    }
}
