package ru.konovaloooov.fra.domain.usecase
import ru.konovaloooov.fra.domain.model.NutritionProfile
import ru.konovaloooov.fra.domain.repository.NutritionProfileRepository
import javax.inject.Inject

class SaveNutritionProfileUseCase @Inject constructor(
    private val repository: NutritionProfileRepository,
    ) {
        suspend operator fun invoke(profile: NutritionProfile) {
            repository.saveProfile(profile)
        }
}
