package ru.konovaloooov.fra.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.konovaloooov.fra.presentation.model.AuthFormState
import ru.konovaloooov.fra.ui.theme.FraGreen
import ru.konovaloooov.fra.ui.theme.FraGreenContainer
import ru.konovaloooov.fra.ui.theme.FraHomeBackground
import ru.konovaloooov.fra.ui.theme.FraTextBrown

@Composable
fun LoginScreen(
    state: AuthFormState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onSignIn: () -> Unit,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthFormContent(
        title = "С возвращением",
        subtitle = "Войдите, чтобы продолжить следить за своим рационом",
        submitLabel = "Войти",
        switchPrompt = "Нет аккаунта?",
        switchLabel = "Регистрация",
        state = state,
        showConfirmPassword = false,
        onEmailChanged = onEmailChanged,
        onPasswordChanged = onPasswordChanged,
        onConfirmPasswordChanged = {},
        onSubmit = onSignIn,
        onSwitch = onRegisterClick,
        modifier = modifier,
    )
}

@Composable
fun RegisterScreen(
    state: AuthFormState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onRegister: () -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthFormContent(
        title = "Создайте аккаунт",
        subtitle = "Сохраняйте дневник питания и получайте персональные рекомендации",
        submitLabel = "Создать аккаунт",
        switchPrompt = "Уже есть аккаунт?",
        switchLabel = "Войти",
        state = state,
        showConfirmPassword = true,
        onEmailChanged = onEmailChanged,
        onPasswordChanged = onPasswordChanged,
        onConfirmPasswordChanged = onConfirmPasswordChanged,
        onSubmit = onRegister,
        onSwitch = onSignInClick,
        modifier = modifier,
    )
}

@Composable
private fun AuthFormContent(
    title: String,
    subtitle: String,
    submitLabel: String,
    switchPrompt: String,
    switchLabel: String,
    state: AuthFormState,
    showConfirmPassword: Boolean,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onSwitch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FraHomeBackground),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 480.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = FraGreenContainer,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RestaurantMenu,
                        contentDescription = null,
                        modifier = Modifier.padding(18.dp).size(38.dp),
                        tint = FraGreen,
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "FRA",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = FraTextBrown,
                )
                Text(
                    text = "Питание в вашем ритме",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(28.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = FraTextBrown,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(22.dp))

                        OutlinedTextField(
                            value = state.email,
                            onValueChange = onEmailChanged,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.isSubmitting,
                            label = { Text("Email") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Email,
                                    contentDescription = null,
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = authFieldColors(),
                            singleLine = true,
                            isError = state.emailError != null,
                            supportingText = state.emailError?.let { message -> { Text(message) } },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next,
                            ),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        PasswordField(
                            value = state.password,
                            onValueChange = onPasswordChanged,
                            label = "Пароль",
                            error = state.passwordError,
                            visible = passwordVisible,
                            onVisibilityChanged = { passwordVisible = !passwordVisible },
                            enabled = !state.isSubmitting,
                            imeAction = if (showConfirmPassword) ImeAction.Next else ImeAction.Done,
                            onDone = if (showConfirmPassword) null else onSubmit,
                        )
                        if (showConfirmPassword) {
                            Spacer(modifier = Modifier.height(12.dp))
                            PasswordField(
                                value = state.confirmPassword,
                                onValueChange = onConfirmPasswordChanged,
                                label = "Повторите пароль",
                                error = state.confirmPasswordError,
                                visible = confirmPasswordVisible,
                                onVisibilityChanged = {
                                    confirmPasswordVisible = !confirmPasswordVisible
                                },
                                enabled = !state.isSubmitting,
                                imeAction = ImeAction.Done,
                                onDone = onSubmit,
                            )
                        }
                        Spacer(modifier = Modifier.height(22.dp))
                        Button(
                            onClick = onSubmit,
                            enabled = !state.isSubmitting,
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FraGreen),
                        ) {
                            if (state.isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            } else {
                                Text(
                                    text = submitLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = switchPrompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = onSwitch, enabled = !state.isSubmitting) {
                        Text(
                            text = switchLabel,
                            color = FraGreen,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    visible: Boolean,
    onVisibilityChanged: () -> Unit,
    enabled: Boolean,
    imeAction: ImeAction,
    onDone: (() -> Unit)?,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
            )
        },
        shape = RoundedCornerShape(16.dp),
        colors = authFieldColors(),
        singleLine = true,
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error) }
        } else {
            null
        },
        visualTransformation = if (visible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(
            onDone = { onDone?.invoke() },
        ),
        trailingIcon = {
            IconButton(onClick = onVisibilityChanged, enabled = enabled) {
                Icon(
                    imageVector = if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (visible) "Скрыть пароль" else "Показать пароль",
                )
            }
        },
    )
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = FraGreen,
    focusedLabelColor = FraGreen,
    cursorColor = FraGreen,
)
