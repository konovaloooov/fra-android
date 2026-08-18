package ru.konovaloooov.fra.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ru.konovaloooov.fra.domain.usecase.ObserveRestaurantsUseCase
import ru.konovaloooov.fra.presentation.model.RestaurantsUiState
import javax.inject.Inject

@HiltViewModel
class RestaurantsViewModel @Inject constructor(
    observeRestaurantsUseCase: ObserveRestaurantsUseCase,
) : ViewModel() {
    val uiState: StateFlow<RestaurantsUiState> = observeRestaurantsUseCase()
        .map { restaurants ->
            if (restaurants.isEmpty()) RestaurantsUiState.Empty
            else RestaurantsUiState.Content(restaurants)
        }
        .catch { emit(RestaurantsUiState.Error("Не удалось загрузить рестораны")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), RestaurantsUiState.Loading)

    private companion object { const val STOP_TIMEOUT_MILLIS = 5_000L }
}
