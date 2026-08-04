package ru.konovaloooov.fra.domain.repository
import ru.konovaloooov.fra.domain.model.DiaryEntry

interface DiaryRepository {
    fun getEntries(): List<DiaryEntry>

    fun addEntry(entry: DiaryEntry)

    fun deleteEntry(entryId: Long)
}