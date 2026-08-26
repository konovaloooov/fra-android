package ru.konovaloooov.fra.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.data.local.entity.DishEntity

@Dao
interface DishDao {
    @Query("SELECT * FROM dishes WHERE restaurantId = :restaurantId ORDER BY name")
    fun observeByRestaurant(restaurantId: Long): Flow<List<DishEntity>>

    @Upsert
    suspend fun upsert(dish: DishEntity)

    @Upsert
    suspend fun upsertAll(dishes: List<DishEntity>)
}
