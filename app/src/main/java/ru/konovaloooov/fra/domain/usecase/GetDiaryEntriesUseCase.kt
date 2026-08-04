package ru.konovaloooov.fra.domain.usecase
import ru.konovaloooov.fra.domain.model.DiaryEntry
import ru.konovaloooov.fra.domain.repository.DiaryRepository
import javax.inject.Inject

class GetDiaryEntriesUseCase @Inject constructor(
    private val repository: DiaryRepository,
    ) {
        operator fun invoke(): List<DiaryEntry> {
            return repository.getEntries()
        }
}