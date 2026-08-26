package ru.konovaloooov.fra.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ru.konovaloooov.fra.data.local.dao.DiaryEntryDao
import ru.konovaloooov.fra.data.local.dao.DishDao
import ru.konovaloooov.fra.data.local.dao.NutritionProfileDao
import ru.konovaloooov.fra.data.local.dao.RestaurantDao
import ru.konovaloooov.fra.data.local.database.FraDatabase
import ru.konovaloooov.fra.data.local.database.MIGRATION_1_2
import ru.konovaloooov.fra.data.local.database.MIGRATION_2_3
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FraDatabase =
        Room.databaseBuilder(context, FraDatabase::class.java, "fra_database")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()

    @Provides
    fun provideNutritionProfileDao(database: FraDatabase): NutritionProfileDao =
        database.nutritionProfileDao()

    @Provides
    fun provideRestaurantDao(database: FraDatabase): RestaurantDao = database.restaurantDao()

    @Provides
    fun provideDishDao(database: FraDatabase): DishDao = database.dishDao()

    @Provides
    fun provideDiaryEntryDao(database: FraDatabase): DiaryEntryDao = database.diaryEntryDao()
}
