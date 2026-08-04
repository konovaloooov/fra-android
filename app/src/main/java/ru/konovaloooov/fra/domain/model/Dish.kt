package ru.konovaloooov.fra.domain.model

data class Dish(
    val id: Long,
    val restaurantId: Long,
    val name: String,
    val nutrients: Nutrients,
)
