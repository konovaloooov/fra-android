package ru.konovaloooov.fra.domain.usecase
import ru.konovaloooov.fra.domain.model.DiaryEntry
import ru.konovaloooov.fra.domain.repository.DiaryRepository
import javax.inject.Inject


class AddDiaryEntryUseCase @Inject constructor(
    private val repository: DiaryRepository,
    ) {
        suspend operator fun invoke(entry: DiaryEntry) {
            require(entry.portionCount > 0) {
                "Количество порций должно быть больше 0"
            }
            repository.addEntry(entry)
        }
}
