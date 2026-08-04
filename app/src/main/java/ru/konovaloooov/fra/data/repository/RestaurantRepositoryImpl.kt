package ru.konovaloooov.fra.data.repository
import ru.konovaloooov.fra.data.source.TestDataSource
import ru.konovaloooov.fra.domain.model.Dish
import ru.konovaloooov.fra.domain.model.Restaurant
import ru.konovaloooov.fra.domain.repository.RestaurantRepository
import javax.inject.Inject

class RestaurantRepositoryImpl @Inject constructor() : RestaurantRepository {
    override fun getRestaurants(): List<Restaurant> {
        return TestDataSource.restaurants
    }

    override fun getRestaurantById(id: Long): Restaurant? {
        return TestDataSource.restaurants.find { restaurant ->
            restaurant.id == id
        }
    }

    override fun getDishesByRestaurant(restaurantId: Long): List<Dish> {
        return TestDataSource.dishes.filter { dish ->
            dish.restaurantId == restaurantId
        }
    }
}