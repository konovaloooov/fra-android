package ru.konovaloooov.fra.data.repository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.konovaloooov.fra.domain.model.NutritionProfile
import ru.konovaloooov.fra.domain.repository.NutritionProfileRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NutritionProfileRepositoryImpl @Inject constructor() : NutritionProfileRepository {
    private val profile = MutableStateFlow<NutritionProfile?>(null)

    override fun observeProfile(): Flow<NutritionProfile?> = profile.asStateFlow()

    override suspend fun saveProfile(profile: NutritionProfile) {
        this.profile.value = profile
    }
}
