package ru.konovaloooov.fra.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.konovaloooov.fra.data.local.dao.DiaryEntryDao
import ru.konovaloooov.fra.data.local.mapper.toDomain
import ru.konovaloooov.fra.data.local.mapper.toEntity
import ru.konovaloooov.fra.domain.model.DiaryEntry
import ru.konovaloooov.fra.domain.repository.DiaryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DiaryRepositoryImpl @Inject constructor(
    private val diaryEntryDao: DiaryEntryDao,
) : DiaryRepository {
    override fun observeEntries(): Flow<List<DiaryEntry>> =
        diaryEntryDao.observeEntries().map { entries -> entries.map { it.toDomain() } }

    override fun observeEntriesBetween(
        startInclusive: Long,
        endExclusive: Long,
    ): Flow<List<DiaryEntry>> =
        diaryEntryDao.observeEntriesBetween(startInclusive, endExclusive)
            .map { entries -> entries.map { it.toDomain() } }

    override suspend fun addEntry(entry: DiaryEntry) {
        diaryEntryDao.insert(entry.toEntity())
    }

    override suspend fun deleteEntry(entryId: Long) {
        diaryEntryDao.deleteById(entryId)
    }
}
