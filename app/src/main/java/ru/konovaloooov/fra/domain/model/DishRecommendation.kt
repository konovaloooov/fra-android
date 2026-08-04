package ru.konovaloooov.fra.domain.model

data class DishRecommendation(
    val dish: Dish,
    val score: Int,
    val status: RecommendationStatus,
    val reasons: List<String>,
)
