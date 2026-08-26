package ru.konovaloooov.fra.data.remote.dto

data class DishRemoteDto(
    val id: String = "",
    val restaurantId: Long = 0,
    val name: String = "",
    val calories: Double = 0.0,
    val proteins: Double = 0.0,
    val fats: Double = 0.0,
    val carbs: Double = 0.0,
)
