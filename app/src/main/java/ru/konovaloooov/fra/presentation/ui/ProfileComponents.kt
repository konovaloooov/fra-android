package ru.konovaloooov.fra.presentation.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ru.konovaloooov.fra.domain.model.ActivityLevel
import ru.konovaloooov.fra.domain.model.Gender
import ru.konovaloooov.fra.domain.model.NutritionGoal
import ru.konovaloooov.fra.presentation.model.ProfileFormState
import ru.konovaloooov.fra.ui.theme.FraFatRed
import ru.konovaloooov.fra.ui.theme.FraGreen
import ru.konovaloooov.fra.ui.theme.FraGreenContainer
import ru.konovaloooov.fra.ui.theme.FraHomeBackground
import ru.konovaloooov.fra.ui.theme.FraTextBrown

@Composable
internal fun ProfileFormContent(
    state: ProfileFormState,
    onGenderChanged: (Gender) -> Unit,
    onAgeChanged: (String) -> Unit,
    onHeightChanged: (String) -> Unit,
    onWeightChanged: (String) -> Unit,
    onActivityLevelChanged: (ActivityLevel) -> Unit,
    onGoalChanged: (NutritionGoal) -> Unit,
    onTargetCaloriesChanged: (String) -> Unit,
    onTargetProteinsChanged: (String) -> Unit,
    onTargetFatsChanged: (String) -> Unit,
    onTargetCarbsChanged: (String) -> Unit,
    onCalculateTarget: () -> Unit,
    onSave: () -> Unit,
    isLoggingOut: Boolean,
    onLogout: () -> Unit,
) {
    val isBusy = state.isSaving || isLoggingOut

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FraHomeBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Профиль",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = FraTextBrown,
            )
            Text(
                text = "Настройте параметры для точных рекомендаций",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        ProfileSectionCard(title = "Основные данные") {
            SelectionGroup(
                title = "Пол",
                options = Gender.entries,
                selected = state.gender,
                label = Gender::uiLabel,
                onSelected = onGenderChanged,
            )
            ProfileNumberField(
                value = state.age,
                onValueChange = onAgeChanged,
                label = "Возраст",
                error = state.validationErrors.age,
                keyboardType = KeyboardType.Number,
            )
            ProfileNumberField(
                value = state.height,
                onValueChange = onHeightChanged,
                label = "Рост, см",
                error = state.validationErrors.height,
                keyboardType = KeyboardType.Number,
            )
            ProfileNumberField(
                value = state.weight,
                onValueChange = onWeightChanged,
                label = "Вес, кг",
                error = state.validationErrors.weight,
                keyboardType = KeyboardType.Decimal,
            )
        }

        ProfileSectionCard(title = "Образ жизни") {
            SelectionGroup(
                title = "Активность",
                options = ActivityLevel.entries,
                selected = state.activityLevel,
                label = ActivityLevel::uiLabel,
                onSelected = onActivityLevelChanged,
            )
            SelectionGroup(
                title = "Цель",
                options = NutritionGoal.entries,
                selected = state.goal,
                label = NutritionGoal::uiLabel,
                onSelected = onGoalChanged,
            )
        }

        ProfileSectionCard(title = "Дневная норма КБЖУ") {
            ProfileNumberField(
                value = state.targetCalories,
                onValueChange = onTargetCaloriesChanged,
                label = "Калории",
                error = state.validationErrors.targetCalories,
                keyboardType = KeyboardType.Number,
            )
            ProfileNumberField(
                value = state.targetProteins,
                onValueChange = onTargetProteinsChanged,
                label = "Белки, г",
                error = state.validationErrors.targetProteins,
                keyboardType = KeyboardType.Number,
            )
            ProfileNumberField(
                value = state.targetFats,
                onValueChange = onTargetFatsChanged,
                label = "Жиры, г",
                error = state.validationErrors.targetFats,
                keyboardType = KeyboardType.Number,
            )
            ProfileNumberField(
                value = state.targetCarbs,
                onValueChange = onTargetCarbsChanged,
                label = "Углеводы, г",
                error = state.validationErrors.targetCarbs,
                keyboardType = KeyboardType.Number,
            )
            Text(
                text = "Рассчитанные значения можно изменить вручную.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = onCalculateTarget,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = FraGreen),
                border = BorderStroke(1.dp, FraGreen),
            ) {
                Text("Рассчитать норму", fontWeight = FontWeight.SemiBold)
            }
        }

        Button(
            onClick = onSave,
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = FraGreen),
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text("Сохранение…")
            } else {
                Text("Сохранить профиль", fontWeight = FontWeight.SemiBold)
            }
        }

        OutlinedButton(
            onClick = onLogout,
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = FraFatRed),
            border = BorderStroke(1.dp, FraFatRed.copy(alpha = 0.65f)),
        ) {
            if (isLoggingOut) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text("Выход…")
            } else {
                Text("Выйти из аккаунта", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ProfileSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = FraTextBrown,
            )
            content()
        }
    }
}

@Composable
private fun ProfileNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    keyboardType: KeyboardType,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = FraGreen,
            focusedLabelColor = FraGreen,
            cursorColor = FraGreen,
        ),
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { message -> { Text(message) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    )
}

@Composable
private fun <T> SelectionGroup(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelected: (T) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = FraTextBrown,
        )
        options.forEach { option ->
            val isSelected = option == selected
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelected(option) },
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) FraGreenContainer else FraHomeBackground,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { onSelected(option) },
                        colors = RadioButtonDefaults.colors(selectedColor = FraGreen),
                    )
                    Text(
                        text = label(option),
                        color = FraTextBrown,
                    )
                }
            }
        }
    }
}

private fun Gender.uiLabel(): String = when (this) {
    Gender.MALE -> "Мужской"
    Gender.FEMALE -> "Женский"
}

private fun ActivityLevel.uiLabel(): String = when (this) {
    ActivityLevel.LOW -> "Низкая"
    ActivityLevel.MEDIUM -> "Средняя"
    ActivityLevel.HIGH -> "Высокая"
}

private fun NutritionGoal.uiLabel(): String = when (this) {
    NutritionGoal.LOSE_WEIGHT -> "Снизить вес"
    NutritionGoal.MAINTAIN_WEIGHT -> "Поддерживать вес"
    NutritionGoal.GAIN_WEIGHT -> "Набрать вес"
}
