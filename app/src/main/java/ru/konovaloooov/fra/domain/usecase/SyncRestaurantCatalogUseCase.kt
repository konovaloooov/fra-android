package ru.konovaloooov.fra.domain.usecase

import javax.inject.Inject
import ru.konovaloooov.fra.domain.repository.CatalogSyncRepository

class SyncRestaurantCatalogUseCase @Inject constructor(
    private val repository: CatalogSyncRepository,
) {
    suspend operator fun invoke() {
        repository.syncCatalog()
    }
}
