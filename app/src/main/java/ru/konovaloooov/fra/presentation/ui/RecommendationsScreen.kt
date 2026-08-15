package ru.konovaloooov.fra.presentation.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.konovaloooov.fra.presentation.viewmodel.RecommendationsViewModel
import ru.konovaloooov.fra.ui.theme.FraHomeBackground

@Composable
fun RecommendationsScreen(
    onBackClick: () -> Unit,
    viewModel: RecommendationsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.lastAddedDishName) {
        if (uiState.lastAddedDishName != null) {
            snackbarHostState.showSnackbar("Блюдо добавлено в дневник")
            viewModel.onAddedMessageShown()
        }
    }

    Scaffold(
        containerColor = FraHomeBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        when {
            uiState.restaurant == null -> MessageContent(
                modifier = Modifier.padding(innerPadding),
                title = "Ресторан не найден",
                description = "Возможно, он больше недоступен.",
                onBackClick = onBackClick,
            )
            uiState.isProfileRequired -> MessageContent(
                modifier = Modifier.padding(innerPadding),
                title = "Профиль питания не настроен",
                description = "Создайте профиль",
                onBackClick = onBackClick,
            )
            uiState.recommendations.isEmpty() -> MessageContent(
                modifier = Modifier.padding(innerPadding),
                title = "Подходящих рекомендаций пока нет",
                description = "В этом ресторане пока нет блюд",
                onBackClick = onBackClick,
            )
            else -> RecommendationsContent(
                modifier = Modifier.padding(innerPadding),
                restaurantName = uiState.restaurant?.name.orEmpty(),
                recommendations = uiState.recommendations,
                onBackClick = onBackClick,
                onAddToDiary = viewModel::addToDiary,
            )
        }
    }
}
