package ru.konovaloooov.fra.domain.sync

sealed interface CatalogSyncState {
    data object Idle : CatalogSyncState
    data object Syncing : CatalogSyncState
    data object Succeeded : CatalogSyncState

    data class Failed(
        val attempt: Long,
    ) : CatalogSyncState
}
