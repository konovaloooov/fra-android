package ru.konovaloooov.fra.domain.usecase
import ru.konovaloooov.fra.domain.model.Restaurant
import ru.konovaloooov.fra.domain.repository.RestaurantRepository
import javax.inject.Inject

class GetRestaurantByIdUseCase @Inject constructor(
    private val repository: RestaurantRepository,
    ) {
        operator fun invoke(id: Long): Restaurant? {
            return repository.getRestaurantById(id)
        }
}