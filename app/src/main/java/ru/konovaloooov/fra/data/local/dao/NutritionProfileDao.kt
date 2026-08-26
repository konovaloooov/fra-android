package ru.konovaloooov.fra.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.data.local.entity.NutritionProfileEntity

@Dao
interface NutritionProfileDao {
    @Query("SELECT * FROM nutrition_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<NutritionProfileEntity?>

    @Upsert
    suspend fun upsert(profile: NutritionProfileEntity)

    @Query("DELETE FROM nutrition_profile")
    suspend fun deleteAll()
}
