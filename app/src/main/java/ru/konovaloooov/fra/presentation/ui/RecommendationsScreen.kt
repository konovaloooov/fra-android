package ru.konovaloooov.fra.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.konovaloooov.fra.domain.model.Dish
import ru.konovaloooov.fra.domain.model.DishRecommendation
import ru.konovaloooov.fra.domain.model.RecommendationStatus
import ru.konovaloooov.fra.domain.model.Nutrients
import ru.konovaloooov.fra.presentation.viewmodel.RecommendationsViewModel
import ru.konovaloooov.fra.ui.theme.FraFatRed
import ru.konovaloooov.fra.ui.theme.FraGreen
import ru.konovaloooov.fra.ui.theme.FraGreenContainer
import ru.konovaloooov.fra.ui.theme.FraHomeBackground
import ru.konovaloooov.fra.ui.theme.FraOrange
import ru.konovaloooov.fra.ui.theme.FraProteinBlue
import ru.konovaloooov.fra.ui.theme.FraTextBrown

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
            uiState.restaurant == null -> {
                MessageContent(
                    modifier = Modifier.padding(innerPadding),
                    title = "Ресторан не найден",
                    description = "Возможно, он больше недоступен.",
                    onBackClick = onBackClick,
                )
            }

            uiState.isProfileRequired -> {
                MessageContent(
                    modifier = Modifier.padding(innerPadding),
                    title = "Профиль питания не настроен",
                    description = "Создайте профиль",
                    onBackClick = onBackClick,
                )
            }

            uiState.recommendations.isEmpty() -> {
                MessageContent(
                    modifier = Modifier.padding(innerPadding),
                    title = "Подходящих рекомендаций пока нет",
                    description = "В этом ресторане пока нет блюд",
                    onBackClick = onBackClick,
                )
            }

            else -> {
                RecommendationsContent(
                    modifier = Modifier.padding(innerPadding),
                    restaurantName = uiState.restaurant?.name.orEmpty(),
                    recommendations = uiState.recommendations,
                    onBackClick = onBackClick,
                    onAddToDiary = viewModel::addToDiary,
                )
            }
        }
    }
}

@Composable
private fun MessageContent(
    modifier: Modifier,
    title: String,
    description: String,
    onBackClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FraHomeBackground),
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.padding(12.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Назад",
                tint = FraTextBrown,
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = FraGreenContainer,
            ) {
                Icon(
                    imageVector = Icons.Outlined.RestaurantMenu,
                    contentDescription = null,
                    modifier = Modifier.padding(18.dp).size(36.dp),
                    tint = FraGreen,
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = FraTextBrown,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun RecommendationsContent(
    modifier: Modifier,
    restaurantName: String,
    recommendations: List<DishRecommendation>,
    onBackClick: () -> Unit,
    onAddToDiary: (Dish) -> Unit,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(FraHomeBackground),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            RecommendationsHeader(
                restaurantName = restaurantName,
                onBackClick = onBackClick,
            )
        }

        items(
            items = recommendations,
            key = { recommendation -> recommendation.dish.id },
        ) { recommendation ->
            RecommendationCard(
                recommendation = recommendation,
                onAddToDiary = { onAddToDiary(recommendation.dish) },
            )
        }
    }
}

@Composable
private fun RecommendationsHeader(
    restaurantName: String,
    onBackClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Назад",
                tint = FraTextBrown,
            )
        }
        Column(modifier = Modifier.padding(start = 4.dp)) {
            Text(
                text = restaurantName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = FraTextBrown,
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
    var expanded by rememberSaveable(dish.id) { androidx.compose.runtime.mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = dish.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = FraTextBrown,
                    )
                    Text(
                        text = "${formatNutrient(dish.nutrients.calories)} ккал на порцию",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (expanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RecommendationStatusChip(status = recommendation.status)
                    Text(
                        text = "${recommendation.score}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = FraGreen,
                    )
                }

                NutritionRow(nutrients = dish.nutrients)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = FraGreen,
                        )
                        Text(
                            text = "Почему рекомендуется",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = FraTextBrown,
                        )
                    }
                    recommendation.reasons.forEach { reason ->
                        Text(
                            text = "• $reason",
                            modifier = Modifier.padding(start = 26.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Button(
                    onClick = onAddToDiary,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FraGreen),
                ) {
                    Text(
                        text = "Добавить в дневник",
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Button(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth().height(38.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FraGreenContainer,
                    contentColor = FraGreen,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp),
            ) {
                Icon(
                    imageVector = if (expanded) {
                        Icons.Outlined.ExpandLess
                    } else {
                        Icons.Outlined.ExpandMore
                    },
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (expanded) "Скрыть подробности" else "Подробнее",
                    modifier = Modifier.padding(start = 6.dp),
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun RecommendationStatusChip(status: RecommendationStatus) {
    val label: String
    val accent: Color

    when (status) {
        RecommendationStatus.RECOMMENDED -> {
            label = "Отлично подходит"
            accent = FraGreen
        }
        RecommendationStatus.PARTIALLY -> {
            label = "Подходит частично"
            accent = FraOrange
        }
        RecommendationStatus.NOT_RECOMMENDED -> {
            label = "Не лучший вариант"
            accent = FraFatRed
        }
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.12f),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = accent,
        )
    }
}

@Composable
private fun NutritionRow(nutrients: Nutrients) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        NutritionValue(
            modifier = Modifier.weight(1f),
            label = "Калории",
            value = formatNutrient(nutrients.calories),
            unit = "ккал",
            color = FraGreen,
        )
        NutritionValue(
            modifier = Modifier.weight(1f),
            label = "Белки",
            value = formatNutrient(nutrients.proteins),
            unit = "г",
            color = FraProteinBlue,
        )
        NutritionValue(
            modifier = Modifier.weight(1f),
            label = "Жиры",
            value = formatNutrient(nutrients.fats),
            unit = "г",
            color = FraFatRed,
        )
        NutritionValue(
            modifier = Modifier.weight(1f),
            label = "Углеводы",
            value = formatNutrient(nutrients.carbs),
            unit = "г",
            color = FraOrange,
        )
    }
}

@Composable
private fun NutritionValue(
    modifier: Modifier,
    label: String,
    value: String,
    unit: String,
    color: Color,
) {
    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(color, RoundedCornerShape(50)),
        )
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            text = "$value $unit",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = FraTextBrown,
            maxLines = 1,
        )
    }
}
