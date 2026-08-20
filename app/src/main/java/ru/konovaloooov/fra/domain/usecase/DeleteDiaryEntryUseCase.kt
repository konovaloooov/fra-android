package ru.konovaloooov.fra.domain.usecase
import ru.konovaloooov.fra.domain.repository.DiaryRepository
import javax.inject.Inject

class DeleteDiaryEntryUseCase @Inject constructor(
    private val repository: DiaryRepository,
    ) {
        suspend operator fun invoke(entryId: Long) {
            repository.deleteEntry(entryId)
        }
}
