package ru.konovaloooov.fra.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.domain.model.AuthUser

interface AuthRepository {
    fun observeCurrentUser(): Flow<AuthUser?>

    suspend fun signIn(email: String, password: String)

    suspend fun register(email: String, password: String)

    suspend fun signOut()
}
