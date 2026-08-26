package ru.konovaloooov.fra.domain.repository

interface LocalUserDataRepository {
    suspend fun clearUserData()
}
