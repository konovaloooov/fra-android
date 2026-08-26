package ru.konovaloooov.fra

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch
import ru.konovaloooov.fra.di.ApplicationScope
import ru.konovaloooov.fra.domain.sync.CatalogSyncCoordinator
import ru.konovaloooov.fra.domain.usecase.ObserveAuthStateUseCase
import javax.inject.Inject

@HiltAndroidApp
class FraApplication : Application() {
    @Inject
    lateinit var catalogSyncCoordinator: CatalogSyncCoordinator

    @Inject
    lateinit var observeAuthStateUseCase: ObserveAuthStateUseCase

    @Inject
    @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            observeAuthStateUseCase()
                .distinctUntilChangedBy { it?.uid }
                .collectLatest { user ->
                    if (user != null) catalogSyncCoordinator.sync()
                }
        }
    }
}
