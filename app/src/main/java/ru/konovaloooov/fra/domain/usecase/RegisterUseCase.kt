package ru.konovaloooov.fra.domain.usecase

import javax.inject.Inject
import ru.konovaloooov.fra.domain.repository.AuthRepository

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String) {
        repository.register(email, password)
    }
}
