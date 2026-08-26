package ru.konovaloooov.fra.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import ru.konovaloooov.fra.presentation.model.AuthFormState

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
        title = "FRA",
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
        title = "Регистрация",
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(
            value = state.email,
            onValueChange = onEmailChanged,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isSubmitting,
            label = { Text("Email") },
            singleLine = true,
            isError = state.emailError != null,
            supportingText = if (state.emailError != null) {
                { Text(state.emailError) }
            } else {
                null
            },
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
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
        )
        if (showConfirmPassword) {
            Spacer(modifier = Modifier.height(12.dp))
            PasswordField(
                value = state.confirmPassword,
                onValueChange = onConfirmPasswordChanged,
                label = "Повторите пароль",
                error = state.confirmPasswordError,
                visible = confirmPasswordVisible,
                onVisibilityChanged = { confirmPasswordVisible = !confirmPasswordVisible },
                enabled = !state.isSubmitting,
                imeAction = ImeAction.Done,
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onSubmit,
            enabled = !state.isSubmitting,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state.isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Text(submitLabel)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(switchPrompt)
            TextButton(onClick = onSwitch, enabled = !state.isSubmitting) {
                Text(switchLabel)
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
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(label) },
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
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction,
        ),
        trailingIcon = {
            IconButton(onClick = onVisibilityChanged) {
                Icon(
                    imageVector = if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (visible) "Скрыть пароль" else "Показать пароль",
                )
            }
        },
    )
}
