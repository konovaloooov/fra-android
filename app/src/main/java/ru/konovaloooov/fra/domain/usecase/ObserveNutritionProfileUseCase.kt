package ru.konovaloooov.fra.domain.usecase

import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.domain.model.NutritionProfile
import ru.konovaloooov.fra.domain.repository.NutritionProfileRepository
import javax.inject.Inject

class ObserveNutritionProfileUseCase @Inject constructor(
    private val repository: NutritionProfileRepository,
) {
    operator fun invoke(): Flow<NutritionProfile?> = repository.observeProfile()
}
