package ru.konovaloooov.fra.data.local

import androidx.room.withTransaction
import ru.konovaloooov.fra.data.local.dao.DishDao
import ru.konovaloooov.fra.data.local.dao.RestaurantDao
import ru.konovaloooov.fra.data.local.database.FraDatabase
import ru.konovaloooov.fra.data.local.mapper.toEntity
import ru.konovaloooov.fra.data.source.TestDataSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseSeeder @Inject constructor(
    private val database: FraDatabase,
    private val restaurantDao: RestaurantDao,
    private val dishDao: DishDao,
) {
    suspend fun seedIfNeeded() {
        database.withTransaction {
            if (restaurantDao.count() == 0) {
                restaurantDao.upsertAll(TestDataSource.restaurants.map { it.toEntity() })
                dishDao.upsertAll(TestDataSource.dishes.map { it.toEntity() })
            }
        }
    }
}
