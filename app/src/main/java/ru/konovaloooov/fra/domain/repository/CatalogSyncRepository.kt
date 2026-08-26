package ru.konovaloooov.fra.domain.repository

interface CatalogSyncRepository {
    suspend fun syncCatalog()
}
