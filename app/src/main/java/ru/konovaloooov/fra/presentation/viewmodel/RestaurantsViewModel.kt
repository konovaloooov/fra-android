package ru.konovaloooov.fra.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.konovaloooov.fra.domain.model.Restaurant
import ru.konovaloooov.fra.domain.sync.CatalogSyncCoordinator
import ru.konovaloooov.fra.domain.sync.CatalogSyncState
import ru.konovaloooov.fra.domain.usecase.ObserveRestaurantsUseCase
import ru.konovaloooov.fra.presentation.model.RestaurantsUiEvent
import ru.konovaloooov.fra.presentation.model.RestaurantsUiState
import javax.inject.Inject

@HiltViewModel
class RestaurantsViewModel @Inject constructor(
    observeRestaurantsUseCase: ObserveRestaurantsUseCase,
    private val catalogSyncCoordinator: CatalogSyncCoordinator,
) : ViewModel() {
    private val _events = MutableSharedFlow<RestaurantsUiEvent>()
    val events = _events.asSharedFlow()

    private val localCatalog = observeRestaurantsUseCase()
        .map<List<Restaurant>, LocalCatalogState> { LocalCatalogState.Data(it) }
        .catch { emit(LocalCatalogState.Error) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, LocalCatalogState.Loading)

    val uiState: StateFlow<RestaurantsUiState> = combine(
        localCatalog,
        catalogSyncCoordinator.state,
    ) { catalog, syncState ->
        when (catalog) {
            LocalCatalogState.Loading -> RestaurantsUiState.Loading
            LocalCatalogState.Error -> RestaurantsUiState.Error("Не удалось загрузить рестораны")
            is LocalCatalogState.Data -> when {
                catalog.restaurants.isNotEmpty() -> RestaurantsUiState.Content(catalog.restaurants)
                syncState is CatalogSyncState.Failed -> {
                    RestaurantsUiState.Error("Не удалось обновить каталог")
                }
                syncState == CatalogSyncState.Succeeded -> RestaurantsUiState.Empty
                else -> RestaurantsUiState.Loading
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        RestaurantsUiState.Loading,
    )

    init {
        viewModelScope.launch {
            combine(localCatalog, catalogSyncCoordinator.state) { catalog, syncState ->
                val hasCachedData = catalog is LocalCatalogState.Data &&
                    catalog.restaurants.isNotEmpty()
                if (hasCachedData && syncState is CatalogSyncState.Failed) syncState.attempt else null
            }
                .distinctUntilChanged()
                .mapNotNull { it }
                .collect {
                    _events.emit(RestaurantsUiEvent.Error("Не удалось обновить каталог"))
                }
        }
    }

    fun retrySync() {
        viewModelScope.launch { catalogSyncCoordinator.sync() }
    }

    private companion object { const val STOP_TIMEOUT_MILLIS = 5_000L }
}

private sealed interface LocalCatalogState {
    data object Loading : LocalCatalogState
    data object Error : LocalCatalogState
    data class Data(val restaurants: List<Restaurant>) : LocalCatalogState
}
