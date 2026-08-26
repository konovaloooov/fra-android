package ru.konovaloooov.fra.domain.repository
import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.domain.model.NutritionProfile

interface NutritionProfileRepository {
    fun observeProfile(): Flow<NutritionProfile?>

    suspend fun saveProfile(profile: NutritionProfile)
}
