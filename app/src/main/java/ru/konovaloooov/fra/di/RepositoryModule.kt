package ru.konovaloooov.fra.di

import ru.konovaloooov.fra.data.repository.CatalogSyncRepositoryImpl
import ru.konovaloooov.fra.data.repository.DiaryRepositoryImpl
import ru.konovaloooov.fra.data.repository.FirebaseAuthRepositoryImpl
import ru.konovaloooov.fra.data.repository.LocalUserDataRepositoryImpl
import ru.konovaloooov.fra.data.repository.NutritionProfileRepositoryImpl
import ru.konovaloooov.fra.data.repository.RestaurantRepositoryImpl
import ru.konovaloooov.fra.domain.repository.AuthRepository
import ru.konovaloooov.fra.domain.repository.CatalogSyncRepository
import ru.konovaloooov.fra.domain.repository.DiaryRepository
import ru.konovaloooov.fra.domain.repository.LocalUserDataRepository
import ru.konovaloooov.fra.domain.repository.NutritionProfileRepository
import ru.konovaloooov.fra.domain.repository.RestaurantRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindCatalogSyncRepository(
        implementation: CatalogSyncRepositoryImpl,
    ): CatalogSyncRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        implementation: FirebaseAuthRepositoryImpl,
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindLocalUserDataRepository(
        implementation: LocalUserDataRepositoryImpl,
    ): LocalUserDataRepository

    @Binds
    @Singleton
    abstract fun bindNutritionProfileRepository(
        implementation: NutritionProfileRepositoryImpl,
    ): NutritionProfileRepository

    @Binds
    @Singleton
    abstract fun bindRestaurantRepository(
        implementation: RestaurantRepositoryImpl,
    ): RestaurantRepository

    @Binds
    @Singleton
    abstract fun bindDiaryRepository(
        implementation: DiaryRepositoryImpl,
    ): DiaryRepository
}
