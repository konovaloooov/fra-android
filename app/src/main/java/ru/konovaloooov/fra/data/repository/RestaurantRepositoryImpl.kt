package ru.konovaloooov.fra.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.konovaloooov.fra.data.local.dao.DishDao
import ru.konovaloooov.fra.data.local.dao.RestaurantDao
import ru.konovaloooov.fra.data.local.mapper.toDomain
import ru.konovaloooov.fra.domain.model.Dish
import ru.konovaloooov.fra.domain.model.Restaurant
import ru.konovaloooov.fra.domain.repository.RestaurantRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RestaurantRepositoryImpl @Inject constructor(
    private val restaurantDao: RestaurantDao,
    private val dishDao: DishDao,
) : RestaurantRepository {
    override fun observeRestaurants(): Flow<List<Restaurant>> =
        restaurantDao.observeRestaurants().map { entities -> entities.map { it.toDomain() } }

    override fun observeRestaurantById(id: Long): Flow<Restaurant?> =
        restaurantDao.observeRestaurantById(id).map { it?.toDomain() }

    override fun observeDishesByRestaurant(restaurantId: Long): Flow<List<Dish>> =
        dishDao.observeByRestaurant(restaurantId).map { entities -> entities.map { it.toDomain() } }
}
