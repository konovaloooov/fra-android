package ru.konovaloooov.fra.domain.usecase

import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.domain.model.Restaurant
import ru.konovaloooov.fra.domain.repository.RestaurantRepository
import javax.inject.Inject

class ObserveRestaurantByIdUseCase @Inject constructor(
    private val repository: RestaurantRepository,
) {
    operator fun invoke(id: Long): Flow<Restaurant?> = repository.observeRestaurantById(id)
}
