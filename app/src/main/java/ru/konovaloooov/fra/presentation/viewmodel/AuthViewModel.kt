package ru.konovaloooov.fra.presentation.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.konovaloooov.fra.domain.usecase.ObserveAuthStateUseCase
import ru.konovaloooov.fra.domain.usecase.RegisterUseCase
import ru.konovaloooov.fra.domain.usecase.SignInUseCase
import ru.konovaloooov.fra.presentation.model.AuthFormState
import ru.konovaloooov.fra.presentation.model.AuthUiEvent
import ru.konovaloooov.fra.presentation.model.AuthUiState

@HiltViewModel
class AuthViewModel @Inject constructor(
    observeAuthStateUseCase: ObserveAuthStateUseCase,
    private val signInUseCase: SignInUseCase,
    private val registerUseCase: RegisterUseCase,
) : ViewModel() {
    private val _formState = MutableStateFlow(AuthFormState())
    val formState = _formState.asStateFlow()

    private val _events = MutableSharedFlow<AuthUiEvent>()
    val events = _events.asSharedFlow()

    val uiState: StateFlow<AuthUiState> = observeAuthStateUseCase()
        .map { user ->
            if (user == null) AuthUiState.Unauthenticated
            else AuthUiState.Authenticated(user)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = AuthUiState.Loading,
        )

    fun onEmailChanged(email: String) {
        _formState.update { it.copy(email = email, emailError = null) }
    }

    fun onPasswordChanged(password: String) {
        _formState.update { it.copy(password = password, passwordError = null) }
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        _formState.update {
            it.copy(confirmPassword = confirmPassword, confirmPasswordError = null)
        }
    }

    fun signIn() {
        val form = _formState.value
        if (form.isSubmitting) return

        val validated = validate(form, requireConfirmation = false) ?: return
        submit { signInUseCase(validated.email, validated.password) }
    }

    fun register() {
        val form = _formState.value
        if (form.isSubmitting) return

        val validated = validate(form, requireConfirmation = true) ?: return
        submit { registerUseCase(validated.email, validated.password) }
    }

    private fun validate(
        form: AuthFormState,
        requireConfirmation: Boolean,
    ): ValidatedCredentials? {
        val email = form.email.trim()
        val emailError = when {
            email.isEmpty() -> "Введите email"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Введите корректный email"
            else -> null
        }
        val passwordError = when {
            form.password.isEmpty() -> "Введите пароль"
            form.password.length < MIN_PASSWORD_LENGTH ->
                "Пароль должен содержать не менее $MIN_PASSWORD_LENGTH символов"
            else -> null
        }
        val confirmPasswordError = when {
            !requireConfirmation -> null
            form.confirmPassword.isEmpty() -> "Повторите пароль"
            form.confirmPassword != form.password -> "Пароли не совпадают"
            else -> null
        }

        _formState.update {
            it.copy(
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError,
            )
        }
        if (emailError != null || passwordError != null || confirmPasswordError != null) {
            return null
        }
        return ValidatedCredentials(email = email, password = form.password)
    }

    private fun submit(operation: suspend () -> Unit) {
        _formState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            try {
                operation()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _events.emit(AuthUiEvent.Error(exception.toAuthMessage()))
            } finally {
                _formState.update { it.copy(isSubmitting = false) }
            }
        }
    }

    private data class ValidatedCredentials(
        val email: String,
        val password: String,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val MIN_PASSWORD_LENGTH = 6
    }
}

private fun Exception.toAuthMessage(): String = when {
    this is FirebaseNetworkException -> "Нет подключения к сети"
    this is FirebaseAuthException -> when (errorCode) {
        "ERROR_WRONG_PASSWORD",
        "ERROR_USER_NOT_FOUND",
        "ERROR_INVALID_CREDENTIAL",
        -> "Неверный email или пароль"
        "ERROR_EMAIL_ALREADY_IN_USE" -> "Аккаунт с таким email уже существует"
        "ERROR_WEAK_PASSWORD" -> "Пароль слишком слабый"
        "ERROR_TOO_MANY_REQUESTS" -> "Слишком много попыток. Попробуйте позже"
        else -> "Не удалось выполнить авторизацию"
    }
    else -> "Не удалось выполнить авторизацию"
}
