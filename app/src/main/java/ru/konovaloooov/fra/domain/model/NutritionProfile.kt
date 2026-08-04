package ru.konovaloooov.fra.domain.model

data class NutritionProfile(
    val gender: Gender,
    val age: Int,
    val height: Int,
    val weight: Double,
    val activityLevel: ActivityLevel,
    val goal: NutritionGoal,
    val dailyTarget: Nutrients,
)
