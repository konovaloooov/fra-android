package ru.konovaloooov.fra.domain.usecase
import ru.konovaloooov.fra.domain.model.NutritionProfile
import ru.konovaloooov.fra.domain.repository.NutritionProfileRepository
import javax.inject.Inject

class GetNutritionProfileUseCase @Inject constructor(
    private val repository: NutritionProfileRepository,
    ) {
        operator fun invoke(): NutritionProfile? {
            return repository.getProfile()
        }
}