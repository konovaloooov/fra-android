package ru.konovaloooov.fra.data.local.mapper

import ru.konovaloooov.fra.data.local.entity.NutritionProfileEntity
import ru.konovaloooov.fra.domain.model.ActivityLevel
import ru.konovaloooov.fra.domain.model.Gender
import ru.konovaloooov.fra.domain.model.Nutrients
import ru.konovaloooov.fra.domain.model.NutritionGoal
import ru.konovaloooov.fra.domain.model.NutritionProfile

fun NutritionProfileEntity.toDomain(): NutritionProfile = NutritionProfile(
    gender = Gender.entries.firstOrNull { it.name == gender } ?: Gender.MALE,
    age = age,
    height = height,
    weight = weight,
    activityLevel = ActivityLevel.entries.firstOrNull { it.name == activityLevel }
        ?: ActivityLevel.MEDIUM,
    goal = NutritionGoal.entries.firstOrNull { it.name == goal } ?: NutritionGoal.MAINTAIN_WEIGHT,
    dailyTarget = Nutrients(
        calories = targetCalories,
        proteins = targetProteins,
        fats = targetFats,
        carbs = targetCarbs,
    ),
)

fun NutritionProfile.toEntity(): NutritionProfileEntity = NutritionProfileEntity(
    gender = gender.name,
    age = age,
    height = height,
    weight = weight,
    activityLevel = activityLevel.name,
    goal = goal.name,
    targetCalories = dailyTarget.calories,
    targetProteins = dailyTarget.proteins,
    targetFats = dailyTarget.fats,
    targetCarbs = dailyTarget.carbs,
)
