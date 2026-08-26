package ru.konovaloooov.fra.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.data.local.entity.RestaurantEntity

@Dao
interface RestaurantDao {
    @Query("SELECT * FROM restaurants WHERE isActive = 1 ORDER BY name")
    fun observeRestaurants(): Flow<List<RestaurantEntity>>

    @Query("SELECT * FROM restaurants WHERE id = :id AND isActive = 1 LIMIT 1")
    fun observeRestaurantById(id: Long): Flow<RestaurantEntity?>

    @Upsert
    suspend fun upsert(restaurant: RestaurantEntity)

    @Upsert
    suspend fun upsertAll(restaurants: List<RestaurantEntity>)

    @Query("UPDATE restaurants SET isActive = 0 WHERE id NOT IN (:activeIds)")
    suspend fun markInactiveExcept(activeIds: List<Long>)

    @Query("UPDATE restaurants SET isActive = 0")
    suspend fun markAllInactive()
}
