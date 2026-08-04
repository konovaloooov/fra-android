package ru.konovaloooov.fra.data.repository
import ru.konovaloooov.fra.domain.model.DiaryEntry
import ru.konovaloooov.fra.domain.repository.DiaryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DiaryRepositoryImpl @Inject constructor() : DiaryRepository {
    private val entries = mutableListOf<DiaryEntry>()

    override fun getEntries(): List<DiaryEntry> {
        return entries.toList()
    }

    override fun addEntry(entry: DiaryEntry) {
        entries.add(entry)
    }

    override fun deleteEntry(entryId: Long) {
        entries.removeAll { entry ->
            entry.id == entryId
        }
    }
}