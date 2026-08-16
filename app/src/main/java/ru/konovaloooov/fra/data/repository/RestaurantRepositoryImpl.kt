package ru.konovaloooov.fra.data.repository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import ru.konovaloooov.fra.data.source.TestDataSource
import ru.konovaloooov.fra.domain.model.Dish
import ru.konovaloooov.fra.domain.model.Restaurant
import ru.konovaloooov.fra.domain.repository.RestaurantRepository
import javax.inject.Inject

class RestaurantRepositoryImpl @Inject constructor() : RestaurantRepository {
    override fun observeRestaurants(): Flow<List<Restaurant>> =
        flowOf(TestDataSource.restaurants)

    override fun observeRestaurantById(id: Long): Flow<Restaurant?> =
        flowOf(TestDataSource.restaurants.find { it.id == id })

    override fun observeDishesByRestaurant(restaurantId: Long): Flow<List<Dish>> =
        flowOf(TestDataSource.dishes.filter { it.restaurantId == restaurantId })
}
