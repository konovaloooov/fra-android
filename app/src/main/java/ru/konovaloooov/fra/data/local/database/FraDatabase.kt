package ru.konovaloooov.fra.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import ru.konovaloooov.fra.data.local.dao.DiaryEntryDao
import ru.konovaloooov.fra.data.local.dao.DishDao
import ru.konovaloooov.fra.data.local.dao.NutritionProfileDao
import ru.konovaloooov.fra.data.local.dao.RestaurantDao
import ru.konovaloooov.fra.data.local.entity.DiaryEntryEntity
import ru.konovaloooov.fra.data.local.entity.DishEntity
import ru.konovaloooov.fra.data.local.entity.NutritionProfileEntity
import ru.konovaloooov.fra.data.local.entity.RestaurantEntity

@Database(
    entities = [
        NutritionProfileEntity::class,
        RestaurantEntity::class,
        DishEntity::class,
        DiaryEntryEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
abstract class FraDatabase : RoomDatabase() {
    abstract fun nutritionProfileDao(): NutritionProfileDao
    abstract fun restaurantDao(): RestaurantDao
    abstract fun dishDao(): DishDao
    abstract fun diaryEntryDao(): DiaryEntryDao
}
