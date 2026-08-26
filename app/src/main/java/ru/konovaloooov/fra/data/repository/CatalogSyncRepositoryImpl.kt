package ru.konovaloooov.fra.data.repository

import androidx.room.withTransaction
import javax.inject.Inject
import javax.inject.Singleton
import ru.konovaloooov.fra.data.local.dao.DishDao
import ru.konovaloooov.fra.data.local.dao.RestaurantDao
import ru.konovaloooov.fra.data.local.database.FraDatabase
import ru.konovaloooov.fra.data.remote.CatalogRemoteDataSource
import ru.konovaloooov.fra.data.remote.mapper.toEntity
import ru.konovaloooov.fra.domain.repository.CatalogSyncRepository

@Singleton
class CatalogSyncRepositoryImpl @Inject constructor(
    private val remoteDataSource: CatalogRemoteDataSource,
    private val database: FraDatabase,
    private val restaurantDao: RestaurantDao,
    private val dishDao: DishDao,
) : CatalogSyncRepository {
    override suspend fun syncCatalog() {
        val remoteRestaurants = remoteDataSource.getRestaurants()
        val remoteDishes = remoteDataSource.getDishes()

        val restaurants = remoteRestaurants.map { it.toEntity() }
        val dishes = remoteDishes.map { it.toEntity() }

        val restaurantIds = restaurants.mapTo(mutableSetOf()) { it.id }
        val orphanDish = dishes.firstOrNull { it.restaurantId !in restaurantIds }
        require(orphanDish == null) {
            "Dish ${orphanDish?.id} references unknown restaurant ${orphanDish?.restaurantId}"
        }

        database.withTransaction {
            restaurantDao.upsertAll(restaurants)
            dishDao.upsertAll(dishes)

            val dishIds = dishes.map { it.id }
            if (dishIds.isEmpty()) {
                dishDao.markAllInactive()
            } else {
                dishDao.markInactiveExcept(dishIds)
            }

            if (restaurantIds.isEmpty()) {
                restaurantDao.markAllInactive()
            } else {
                restaurantDao.markInactiveExcept(restaurantIds.toList())
            }
        }
    }
}
