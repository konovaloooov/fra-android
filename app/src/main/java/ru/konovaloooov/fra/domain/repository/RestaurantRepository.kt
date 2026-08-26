package ru.konovaloooov.fra.domain.repository
import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.domain.model.Dish
import ru.konovaloooov.fra.domain.model.Restaurant

interface RestaurantRepository {
    fun observeRestaurants(): Flow<List<Restaurant>>

    fun observeRestaurantById(id: Long): Flow<Restaurant?>

    fun observeDishesByRestaurant(restaurantId: Long): Flow<List<Dish>>
}
