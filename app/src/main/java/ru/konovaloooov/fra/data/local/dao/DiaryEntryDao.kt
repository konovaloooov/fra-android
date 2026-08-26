package ru.konovaloooov.fra.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.data.local.entity.DiaryEntryEntity
import ru.konovaloooov.fra.data.local.relation.DiaryEntryWithDish

@Dao
interface DiaryEntryDao {
    @Transaction
    @Query("SELECT * FROM diary_entries ORDER BY consumedAt DESC, id DESC")
    fun observeEntries(): Flow<List<DiaryEntryWithDish>>

    @Transaction
    @Query(
        """
        SELECT * FROM diary_entries
        WHERE consumedAt >= :startInclusive AND consumedAt < :endExclusive
        ORDER BY consumedAt DESC, id DESC
        """,
    )
    fun observeEntriesBetween(
        startInclusive: Long,
        endExclusive: Long,
    ): Flow<List<DiaryEntryWithDish>>

    @Insert
    suspend fun insert(entry: DiaryEntryEntity): Long

    @Query("DELETE FROM diary_entries WHERE id = :entryId")
    suspend fun deleteById(entryId: Long)

    @Query("DELETE FROM diary_entries")
    suspend fun deleteAll()
}
