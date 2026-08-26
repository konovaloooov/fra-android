package ru.konovaloooov.fra.domain.model

data class DiaryEntry(
    val id: Long,
    val dish: Dish,
    val mealType: MealType,
    val portionCount: Int,
    val consumedAt: Long,
)
