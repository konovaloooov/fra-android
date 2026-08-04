package ru.konovaloooov.fra.presentation.viewmodel
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.konovaloooov.fra.domain.usecase.DeleteDiaryEntryUseCase
import ru.konovaloooov.fra.domain.usecase.GetDiaryEntriesUseCase
import ru.konovaloooov.fra.presentation.model.DiaryUiState
import javax.inject.Inject

@HiltViewModel
class DiaryViewModel @Inject constructor(
    private val getDiaryEntriesUseCase: GetDiaryEntriesUseCase,
    private val deleteDiaryEntryUseCase: DeleteDiaryEntryUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DiaryUiState(),
    )

    val uiState: StateFlow<DiaryUiState> =
        _uiState.asStateFlow()

    init {
        loadEntries()
    }

    fun deleteEntry(entryId: Long) {
        deleteDiaryEntryUseCase(entryId)
        loadEntries()
    }

    private fun loadEntries() {
        _uiState.value = DiaryUiState(
            entries = getDiaryEntriesUseCase(),
        )
    }
}