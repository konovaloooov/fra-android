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
import androidx.compose.material3.Button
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
import ru.konovaloooov.fra.domain.model.DiaryEntry
import ru.konovaloooov.fra.presentation.viewmodel.DiaryViewModel
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun DiaryScreen(
    viewModel: DiaryViewModel = hiltViewModel(),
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

    if (uiState.entries.isEmpty()) {
        EmptyDiaryContent()
    } else {
        DiaryContent(
            entries = uiState.entries,
            onDeleteEntry = viewModel::deleteEntry,
        )
    }
}

@Composable
private fun EmptyDiaryContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Дневник пока пуст",
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun DiaryContent(
    entries: List<DiaryEntry>,
    onDeleteEntry: (Long) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = entries,
            key = { entry ->
                entry.id
            },
        ) { entry ->
            DiaryEntryCard(
                entry = entry,
                onDelete = {
                    onDeleteEntry(entry.id)
                },
            )
        }
    }
}

@Composable
private fun DiaryEntryCard(
    entry: DiaryEntry,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = entry.dish.name,
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                text = "Приём пищи: ${entry.mealType}",
                style = MaterialTheme.typography.bodyMedium,
            )

            Text(
                text = "Порций: ${entry.portionCount}",
                style = MaterialTheme.typography.bodyMedium,
            )

            Text(
                text = "${entry.dish.nutrients.calories} ккал за порцию",
                style = MaterialTheme.typography.bodyMedium,
            )

            Button(
                onClick = onDelete,
            ) {
                Text(text = "Удалить")
            }
        }
    }
}