package ru.konovaloooov.fra.presentation.ui
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import ru.konovaloooov.fra.domain.model.NutritionProfile
import ru.konovaloooov.fra.presentation.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val profile = uiState.profile

    if (profile == null) {
        EmptyProfileContent(
            onCreateProfile = viewModel::createDemoProfile,
        )
    } else {
        ProfileContent(
            profile = profile,
        )
    }
}

@Composable
private fun EmptyProfileContent(
    onCreateProfile: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Профиль ещё не создан",
                style = MaterialTheme.typography.titleMedium,
            )

            Button(
                onClick = onCreateProfile,
            ) {
                Text(text = "Создать демонстрационный профиль")
            }
        }
    }
}

@Composable
private fun ProfileContent(
    profile: NutritionProfile,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Профиль питания",
            style = MaterialTheme.typography.headlineSmall,
        )

        ProfileCard(
            profile = profile,
        )

        DailyTargetCard(
            profile = profile,
        )
    }
}

@Composable
private fun ProfileCard(
    profile: NutritionProfile,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Основные данные",
                style = MaterialTheme.typography.titleMedium,
            )

            Text(text = "Пол: ${profile.gender}")
            Text(text = "Возраст: ${profile.age}")
            Text(text = "Рост: ${profile.height} см")
            Text(text = "Вес: ${profile.weight} кг")
            Text(text = "Активность: ${profile.activityLevel}")
            Text(text = "Цель: ${profile.goal}")
        }
    }
}

@Composable
private fun DailyTargetCard(
    profile: NutritionProfile,
) {
    val target = profile.dailyTarget

    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Дневная норма",
                style = MaterialTheme.typography.titleMedium,
            )

            Text(text = "Калории: ${target.calories} ккал")
            Text(text = "Белки: ${target.proteins} г")
            Text(text = "Жиры: ${target.fats} г")
            Text(text = "Углеводы: ${target.carbs} г")
        }
    }
}