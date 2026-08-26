package ru.konovaloooov.fra.domain.sync

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import ru.konovaloooov.fra.domain.usecase.SyncRestaurantCatalogUseCase

@Singleton
class CatalogSyncCoordinator @Inject constructor(
    private val syncRestaurantCatalogUseCase: SyncRestaurantCatalogUseCase,
) {
    private val syncMutex = Mutex()
    private val _state = MutableStateFlow<CatalogSyncState>(CatalogSyncState.Idle)
    val state = _state.asStateFlow()

    private var failedAttempt = 0L

    suspend fun sync() {
        if (!syncMutex.tryLock()) return

        val previousState = _state.value
        _state.value = CatalogSyncState.Syncing
        try {
            syncRestaurantCatalogUseCase()
            _state.value = CatalogSyncState.Succeeded
        } catch (exception: CancellationException) {
            _state.value = previousState
            throw exception
        } catch (_: Exception) {
            failedAttempt += 1
            _state.value = CatalogSyncState.Failed(failedAttempt)
        } finally {
            syncMutex.unlock()
        }
    }
}
