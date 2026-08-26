package ru.konovaloooov.fra.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.data.local.entity.RestaurantEntity

@Dao
interface RestaurantDao {
    @Query("SELECT COUNT(*) FROM restaurants")
    suspend fun count(): Int

    @Query("SELECT * FROM restaurants ORDER BY name")
    fun observeRestaurants(): Flow<List<RestaurantEntity>>

    @Query("SELECT * FROM restaurants WHERE id = :id LIMIT 1")
    fun observeRestaurantById(id: Long): Flow<RestaurantEntity?>

    @Upsert
    suspend fun upsert(restaurant: RestaurantEntity)

    @Upsert
    suspend fun upsertAll(restaurants: List<RestaurantEntity>)
}
