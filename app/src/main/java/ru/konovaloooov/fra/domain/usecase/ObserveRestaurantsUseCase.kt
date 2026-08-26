package ru.konovaloooov.fra.domain.usecase

import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.domain.model.Restaurant
import ru.konovaloooov.fra.domain.repository.RestaurantRepository
import javax.inject.Inject

class ObserveRestaurantsUseCase @Inject constructor(
    private val repository: RestaurantRepository,
) {
    operator fun invoke(): Flow<List<Restaurant>> = repository.observeRestaurants()
}
