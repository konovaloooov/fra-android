package ru.konovaloooov.fra.domain.usecase

import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.domain.model.Dish
import ru.konovaloooov.fra.domain.repository.RestaurantRepository
import javax.inject.Inject

class ObserveDishesByRestaurantUseCase @Inject constructor(
    private val repository: RestaurantRepository,
) {
    operator fun invoke(restaurantId: Long): Flow<List<Dish>> =
        repository.observeDishesByRestaurant(restaurantId)
}
