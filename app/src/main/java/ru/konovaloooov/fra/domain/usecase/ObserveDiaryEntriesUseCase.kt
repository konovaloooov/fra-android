package ru.konovaloooov.fra.domain.usecase

import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.domain.model.DiaryEntry
import ru.konovaloooov.fra.domain.repository.DiaryRepository
import javax.inject.Inject

class ObserveDiaryEntriesUseCase @Inject constructor(
    private val repository: DiaryRepository,
) {
    operator fun invoke(): Flow<List<DiaryEntry>> = repository.observeEntries()
}
