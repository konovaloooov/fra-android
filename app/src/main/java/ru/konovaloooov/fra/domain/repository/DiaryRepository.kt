package ru.konovaloooov.fra.domain.repository
import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.domain.model.DiaryEntry

interface DiaryRepository {
    fun observeEntries(): Flow<List<DiaryEntry>>

    fun observeEntriesBetween(
        startInclusive: Long,
        endExclusive: Long,
    ): Flow<List<DiaryEntry>>

    suspend fun addEntry(entry: DiaryEntry)

    suspend fun deleteEntry(entryId: Long)
}
