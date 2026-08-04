package ru.konovaloooov.fra.presentation.ui
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import ru.konovaloooov.fra.domain.model.DailySummary
import ru.konovaloooov.fra.domain.model.Nutrients
import ru.konovaloooov.fra.presentation.viewmodel.HomeViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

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
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Создайте профиль питания",
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun HomeContent(
    summary: DailySummary,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Дневная сводка",
            style = MaterialTheme.typography.headlineSmall,
        )

        NutrientsCard(
            title = "Дневная цель",
            nutrients = summary.target,
        )

        NutrientsCard(
            title = "Потреблено",
            nutrients = summary.consumed,
        )

        NutrientsCard(
            title = "Осталось",
            nutrients = summary.remaining,
        )
    }
}

@Composable
private fun NutrientsCard(
    title: String,
    nutrients: Nutrients,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )

            Text(text = "Калории: ${nutrients.calories} ккал")
            Text(text = "Белки: ${nutrients.proteins} г")
            Text(text = "Жиры: ${nutrients.fats} г")
            Text(text = "Углеводы: ${nutrients.carbs} г")
        }
    }
}