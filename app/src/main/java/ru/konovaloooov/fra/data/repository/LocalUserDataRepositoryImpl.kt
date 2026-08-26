package ru.konovaloooov.fra.data.repository

import androidx.room.withTransaction
import javax.inject.Inject
import javax.inject.Singleton
import ru.konovaloooov.fra.data.local.dao.DiaryEntryDao
import ru.konovaloooov.fra.data.local.dao.NutritionProfileDao
import ru.konovaloooov.fra.data.local.database.FraDatabase
import ru.konovaloooov.fra.domain.repository.LocalUserDataRepository

@Singleton
class LocalUserDataRepositoryImpl @Inject constructor(
    private val database: FraDatabase,
    private val diaryEntryDao: DiaryEntryDao,
    private val nutritionProfileDao: NutritionProfileDao,
) : LocalUserDataRepository {
    override suspend fun clearUserData() {
        database.withTransaction {
            diaryEntryDao.deleteAll()
            nutritionProfileDao.deleteAll()
        }
    }
}
