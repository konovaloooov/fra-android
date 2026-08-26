package ru.konovaloooov.fra.domain.usecase

import javax.inject.Inject
import ru.konovaloooov.fra.domain.repository.AuthRepository

class SignOutUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke() {
        repository.signOut()
    }
}
