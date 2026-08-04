package ru.konovaloooov.fra.domain.repository
import ru.konovaloooov.fra.domain.model.NutritionProfile

interface NutritionProfileRepository {
    fun getProfile(): NutritionProfile?

    fun saveProfile(profile: NutritionProfile)
}