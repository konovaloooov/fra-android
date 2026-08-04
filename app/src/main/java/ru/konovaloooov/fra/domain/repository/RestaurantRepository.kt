package ru.konovaloooov.fra.domain.repository
import ru.konovaloooov.fra.domain.model.Dish
import ru.konovaloooov.fra.domain.model.Restaurant

interface RestaurantRepository {
    fun getRestaurants(): List<Restaurant>

    fun getRestaurantById(id: Long): Restaurant?

    fun getDishesByRestaurant(restaurantId: Long): List<Dish>
}