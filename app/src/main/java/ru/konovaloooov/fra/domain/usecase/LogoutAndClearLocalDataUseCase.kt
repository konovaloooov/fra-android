package ru.konovaloooov.fra.domain.usecase

import javax.inject.Inject
import ru.konovaloooov.fra.domain.repository.LocalUserDataRepository

class LogoutAndClearLocalDataUseCase @Inject constructor(
    private val localUserDataRepository: LocalUserDataRepository,
    private val signOutUseCase: SignOutUseCase,
) {
    suspend operator fun invoke() {
        localUserDataRepository.clearUserData()
        signOutUseCase()
    }
}
