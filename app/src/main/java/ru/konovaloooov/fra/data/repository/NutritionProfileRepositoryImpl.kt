package ru.konovaloooov.fra.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.konovaloooov.fra.data.local.dao.NutritionProfileDao
import ru.konovaloooov.fra.data.local.mapper.toDomain
import ru.konovaloooov.fra.data.local.mapper.toEntity
import ru.konovaloooov.fra.domain.model.NutritionProfile
import ru.konovaloooov.fra.domain.repository.NutritionProfileRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NutritionProfileRepositoryImpl @Inject constructor(
    private val nutritionProfileDao: NutritionProfileDao,
) : NutritionProfileRepository {
    override fun observeProfile(): Flow<NutritionProfile?> =
        nutritionProfileDao.observeProfile().map { it?.toDomain() }

    override suspend fun saveProfile(profile: NutritionProfile) {
        nutritionProfileDao.upsert(profile.toEntity())
    }
}
