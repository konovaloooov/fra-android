package ru.konovaloooov.fra

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ru.konovaloooov.fra.di.ApplicationScope
import ru.konovaloooov.fra.domain.sync.CatalogSyncCoordinator
import javax.inject.Inject

@HiltAndroidApp
class FraApplication : Application() {
    @Inject
    lateinit var catalogSyncCoordinator: CatalogSyncCoordinator

    @Inject
    @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch { catalogSyncCoordinator.sync() }
    }
}
