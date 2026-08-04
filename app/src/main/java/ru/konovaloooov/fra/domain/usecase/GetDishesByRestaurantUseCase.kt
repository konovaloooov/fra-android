package ru.konovaloooov.fra.domain.usecase
import ru.konovaloooov.fra.domain.model.Dish
import ru.konovaloooov.fra.domain.repository.RestaurantRepository
import javax.inject.Inject

class GetDishesByRestaurantUseCase @Inject constructor(
    private val repository: RestaurantRepository,
    ) {
        operator fun invoke(restaurantId: Long): List<Dish> {
            return repository.getDishesByRestaurant(restaurantId)
        }
}