package ru.konovaloooov.fra.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.konovaloooov.fra.domain.model.DishRecommendation
import ru.konovaloooov.fra.domain.model.Dish
import ru.konovaloooov.fra.presentation.viewmodel.RecommendationsViewModel
import androidx.compose.material3.Button

@Composable
fun RecommendationsScreen(
    viewModel: RecommendationsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when {
        uiState.isProfileRequired -> {
            MessageContent(
                message = "Сначала создайте профиль питания",
            )
        }

        uiState.recommendations.isEmpty() -> {
            MessageContent(
                message = "Для этого ресторана блюда не найдены",
            )
        }

        else -> {
            RecommendationsContent(
                restaurantName = uiState.restaurant?.name.orEmpty(),
                recommendations = uiState.recommendations,
                lastAddedDishName = uiState.lastAddedDishName,
                onAddToDiary = viewModel::addToDiary,
            )
        }
    }
}

@Composable
private fun MessageContent(
    message: String,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun RecommendationsContent(
    restaurantName: String,
    recommendations: List<DishRecommendation>,
    lastAddedDishName: String?,
    onAddToDiary: (Dish) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = restaurantName,
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        if (lastAddedDishName != null) {
            item {
                Text(
                    text = "$lastAddedDishName добавлено в дневник",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        items(
            items = recommendations,
            key = { recommendation ->
                recommendation.dish.id
            },
        ) { recommendation ->
            RecommendationCard(
                recommendation = recommendation,
                onAddToDiary = {
                    onAddToDiary(recommendation.dish)
                },
            )
        }
    }
}

@Composable
private fun RecommendationCard(
    recommendation: DishRecommendation,
    onAddToDiary: () -> Unit,
) {
    val dish = recommendation.dish
    val nutrients = dish.nutrients

    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = dish.name,
                style = MaterialTheme.typography.titleMedium,
            )

            Text(text = "Рейтинг: ${recommendation.score}/100")
            Text(text = "Статус: ${recommendation.status}")

            Text(
                text = "${nutrients.calories} ккал • " +
                        "Б ${nutrients.proteins} • " +
                        "Ж ${nutrients.fats} • " +
                        "У ${nutrients.carbs}",
            )

            recommendation.reasons.forEach { reason ->
                Text(
                    text = "• $reason",
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Button(
                onClick = onAddToDiary,
            ) {
                Text(text = "Добавить в дневник")
            }
        }
    }
}