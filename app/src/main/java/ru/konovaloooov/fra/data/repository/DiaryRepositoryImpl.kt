package ru.konovaloooov.fra.data.repository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ru.konovaloooov.fra.domain.model.DiaryEntry
import ru.konovaloooov.fra.domain.repository.DiaryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DiaryRepositoryImpl @Inject constructor() : DiaryRepository {
    private val entries = MutableStateFlow<List<DiaryEntry>>(emptyList())

    override fun observeEntries(): Flow<List<DiaryEntry>> = entries.asStateFlow()

    override suspend fun addEntry(entry: DiaryEntry) {
        entries.update { current -> current + entry }
    }

    override suspend fun deleteEntry(entryId: Long) {
        entries.update { current -> current.filterNot { it.id == entryId } }
    }
}
