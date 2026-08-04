package ru.konovaloooov.fra.domain.usecase
import ru.konovaloooov.fra.domain.model.Restaurant
import ru.konovaloooov.fra.domain.repository.RestaurantRepository
import javax.inject.Inject

class GetRestaurantsUseCase @Inject constructor(
    private val repository: RestaurantRepository,
    ) {
        operator fun invoke(): List<Restaurant> {
            return repository.getRestaurants()
        }
}
