package ru.konovaloooov.fra.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.konovaloooov.fra.domain.model.DailySummary
import ru.konovaloooov.fra.presentation.viewmodel.HomeViewModel
import ru.konovaloooov.fra.ui.theme.FraGreen
import ru.konovaloooov.fra.ui.theme.FraGreenContainer
import ru.konovaloooov.fra.ui.theme.FraHomeBackground
import ru.konovaloooov.fra.ui.theme.FraOrange
import ru.konovaloooov.fra.ui.theme.FraProteinBlue
import ru.konovaloooov.fra.ui.theme.FraFatRed
import ru.konovaloooov.fra.ui.theme.FraTextBrown
import java.util.Locale
import kotlin.math.abs

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val summary = uiState.dailySummary
    if (summary == null) {
        EmptyHomeContent()
    } else {
        HomeContent(
            summary = summary,
        )
    }
}

@Composable
private fun EmptyHomeContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FraHomeBackground)
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = FraGreenContainer),
        ) {
            Icon(
                imageVector = Icons.Outlined.RestaurantMenu,
                contentDescription = null,
                modifier = Modifier.padding(20.dp).size(40.dp),
                tint = FraGreen,
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Профиль питания не настроен",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Создайте профиль.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun HomeContent(summary: DailySummary) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FraHomeBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Сегодня",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = FraTextBrown,
            )
            Text(
                text = "Ваша дневная сводка",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        DailyNutritionCard(summary = summary)
    }
}

@Composable
private fun DailyNutritionCard(summary: DailySummary) {
    val calorieProgress = progressOf(
        consumed = summary.consumed.calories,
        target = summary.target.calories,
    )
    val exceeded = summary.remaining.calories < 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CalorieValue(
                    modifier = Modifier.weight(1f),
                    label = "Цель",
                    value = summary.target.calories,
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(34.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
                CalorieValue(
                    modifier = Modifier.weight(1f).padding(start = 18.dp),
                    label = "Потреблено",
                    value = summary.consumed.calories,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier.size(224.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxSize(),
                    color = FraGreenContainer,
                    strokeWidth = 16.dp,
                )
                CircularProgressIndicator(
                    progress = { calorieProgress },
                    modifier = Modifier.fillMaxSize(),
                    color = FraGreen,
                    strokeWidth = 16.dp,
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (exceeded) "Норма превышена на" else "Осталось",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = formatNutrient(abs(summary.remaining.calories)),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = FraTextBrown,
                    )
                    Text(
                        text = "ккал",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NutrientProgress(
                    modifier = Modifier.weight(1f),
                    title = "Белки",
                    consumed = summary.consumed.proteins,
                    target = summary.target.proteins,
                    color = FraProteinBlue,
                )
                NutrientProgress(
                    modifier = Modifier.weight(1f),
                    title = "Углеводы",
                    consumed = summary.consumed.carbs,
                    target = summary.target.carbs,
                    color = FraOrange,
                )
                NutrientProgress(
                    modifier = Modifier.weight(1f),
                    title = "Жиры",
                    consumed = summary.consumed.fats,
                    target = summary.target.fats,
                    color = FraFatRed,
                )
            }
        }
    }
}

@Composable
private fun CalorieValue(
    modifier: Modifier,
    label: String,
    value: Double,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "${formatNutrient(value)} ккал",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = FraTextBrown,
        )
    }
}

@Composable
private fun NutrientProgress(
    modifier: Modifier,
    title: String,
    consumed: Double,
    target: Double,
    color: Color,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(42.dp),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(
                progress = { 1f },
                modifier = Modifier.fillMaxSize(),
                color = color.copy(alpha = 0.12f),
                strokeWidth = 4.dp,
            )
            CircularProgressIndicator(
                progress = { progressOf(consumed, target) },
                modifier = Modifier.fillMaxSize(),
                color = color,
                strokeWidth = 4.dp,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = FraTextBrown,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${formatNutrient(consumed)} / ${formatNutrient(target)} г",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private fun progressOf(consumed: Double, target: Double): Float {
    if (!consumed.isFinite() || !target.isFinite() || target <= 0.0) return 0f
    return (consumed / target).toFloat().coerceIn(0f, 1f)
}

private fun formatNutrient(value: Double): String {
    if (!value.isFinite()) return "0"
    return if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        String.format(Locale.getDefault(), "%.1f", value)
    }
}
