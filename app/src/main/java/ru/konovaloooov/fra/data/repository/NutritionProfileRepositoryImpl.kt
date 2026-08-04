package ru.konovaloooov.fra.data.repository
import ru.konovaloooov.fra.domain.model.NutritionProfile
import ru.konovaloooov.fra.domain.repository.NutritionProfileRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NutritionProfileRepositoryImpl @Inject constructor() : NutritionProfileRepository {
    private var profile: NutritionProfile? = null

    override fun getProfile(): NutritionProfile? {
        return profile
    }

    override fun saveProfile(profile: NutritionProfile) {
        this.profile = profile
    }
}