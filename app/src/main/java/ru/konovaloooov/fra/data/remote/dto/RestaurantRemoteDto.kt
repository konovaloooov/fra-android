package ru.konovaloooov.fra.data.remote.dto

data class RestaurantRemoteDto(
    val id: Long = 0,
    val name: String = "",
    val cuisine: String = "",
    val isActive: Boolean = true,
)
