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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.RestaurantMenu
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.konovaloooov.fra.domain.model.DailySummary
import ru.konovaloooov.fra.domain.model.DiaryEntry
import ru.konovaloooov.fra.domain.model.MealType
import ru.konovaloooov.fra.presentation.viewmodel.DiaryViewModel
import ru.konovaloooov.fra.ui.theme.FraFatRed
import ru.konovaloooov.fra.ui.theme.FraGreen
import ru.konovaloooov.fra.ui.theme.FraGreenContainer
import ru.konovaloooov.fra.ui.theme.FraHomeBackground
import ru.konovaloooov.fra.ui.theme.FraTextBrown

@Composable
fun DiaryScreen(
    viewModel: DiaryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.showDeletionMessage) {
        if (uiState.showDeletionMessage) {
            snackbarHostState.showSnackbar("Запись удалена из дневника")
            viewModel.onDeletionMessageShown()
        }
    }

    Scaffold(
        containerColor = FraHomeBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        DiaryContent(
            modifier = Modifier.padding(innerPadding),
            entries = uiState.entries,
            dailySummary = uiState.dailySummary,
            onDeleteEntry = viewModel::deleteEntry,
        )
    }
}

@Composable
private fun DiaryContent(
    modifier: Modifier,
    entries: List<DiaryEntry>,
    dailySummary: DailySummary?,
    onDeleteEntry: (Long) -> Unit,
) {
    val mealSections = MealType.entries.mapNotNull { mealType ->
        val mealEntries = entries.filter { entry -> entry.mealType == mealType }
        if (mealEntries.isEmpty()) null else mealType to mealEntries
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(FraHomeBackground),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Дневник",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = FraTextBrown,
                )
                Text(
                    text = "Сегодня",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (dailySummary != null) {
            item { DiarySummaryCard(summary = dailySummary) }
        } else {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = FraGreenContainer,
                ) {
                    Text(
                        text = "Настройте профиль, чтобы увидеть дневную сводку.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = FraTextBrown,
                    )
                }
            }
        }

        if (entries.isEmpty()) {
            item { EmptyDiaryContent() }
        } else {
            mealSections.forEach { (mealType, mealEntries) ->
                item(key = mealType.name) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = mealType.displayName(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = FraTextBrown,
                        )
                        mealEntries.forEach { entry ->
                            DiaryEntryCard(
                                entry = entry,
                                onDelete = { onDeleteEntry(entry.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiarySummaryCard(summary: DailySummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = FraGreenContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Потреблено сегодня",
                style = MaterialTheme.typography.bodyMedium,
                color = FraTextBrown.copy(alpha = 0.75f),
            )
            Text(
                text = "${formatNutrient(summary.consumed.calories)} ккал",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = FraTextBrown,
            )
            Text(
                text = "Б ${formatNutrient(summary.consumed.proteins)} г  •  " +
                    "Ж ${formatNutrient(summary.consumed.fats)} г  •  " +
                    "У ${formatNutrient(summary.consumed.carbs)} г",
                style = MaterialTheme.typography.bodyMedium,
                color = FraTextBrown.copy(alpha = 0.75f),
            )
        }
    }
}

@Composable
private fun EmptyDiaryContent() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Icon(
                imageVector = Icons.Outlined.RestaurantMenu,
                contentDescription = null,
                modifier = Modifier.padding(18.dp).size(36.dp),
                tint = FraGreen,
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Сегодня пока нет записей",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = FraTextBrown,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Добавьте подходящее блюдо из рекомендаций, и оно появится здесь.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DiaryEntryCard(
    entry: DiaryEntry,
    onDelete: () -> Unit,
) {
    val nutrients = entry.dish.nutrients
    val portionCount = entry.portionCount.toDouble()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 8.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = entry.dish.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = FraTextBrown,
                )
                Text(
                    text = formatPortions(entry.portionCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${formatNutrient(nutrients.calories * portionCount)} ккал  •  " +
                        "Б ${formatNutrient(nutrients.proteins * portionCount)} г  •  " +
                        "Ж ${formatNutrient(nutrients.fats * portionCount)} г  •  " +
                        "У ${formatNutrient(nutrients.carbs * portionCount)} г",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Удалить ${entry.dish.name}",
                    tint = FraFatRed.copy(alpha = 0.75f),
                )
            }
        }
    }
}

private fun MealType.displayName(): String {
    return when (this) {
        MealType.BREAKFAST -> "Завтрак"
        MealType.LUNCH -> "Обед"
        MealType.DINNER -> "Ужин"
        MealType.SNACK -> "Перекус"
    }
}

private fun formatPortions(portionCount: Int): String {
    val lastTwoDigits = portionCount % 100
    val lastDigit = portionCount % 10
    val word = when {
        lastTwoDigits in 11..14 -> "порций"
        lastDigit == 1 -> "порция"
        lastDigit in 2..4 -> "порции"
        else -> "порций"
    }
    return "$portionCount $word"
}
