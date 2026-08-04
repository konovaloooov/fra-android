package ru.konovaloooov.fra.presentation.viewmodel
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.konovaloooov.fra.domain.usecase.GetRestaurantsUseCase
import ru.konovaloooov.fra.presentation.model.RestaurantsUiState
import javax.inject.Inject

@HiltViewModel
class RestaurantsViewModel @Inject constructor(
    getRestaurantsUseCase: GetRestaurantsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        RestaurantsUiState(
            restaurants = getRestaurantsUseCase(),
        ),
    )

    val uiState: StateFlow<RestaurantsUiState> =
        _uiState.asStateFlow()
}