package ru.konovaloooov.fra.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.domain.model.AuthUser
import ru.konovaloooov.fra.domain.repository.AuthRepository

class ObserveAuthStateUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    operator fun invoke(): Flow<AuthUser?> = repository.observeCurrentUser()
}
