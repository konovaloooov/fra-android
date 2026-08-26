package ru.konovaloooov.fra.data.local.mapper

import ru.konovaloooov.fra.data.local.entity.DishEntity
import ru.konovaloooov.fra.domain.model.Dish
import ru.konovaloooov.fra.domain.model.Nutrients

fun DishEntity.toDomain(): Dish = Dish(
    id = id,
    restaurantId = restaurantId,
    name = name,
    nutrients = Nutrients(
        calories = calories,
        proteins = proteins,
        fats = fats,
        carbs = carbs,
    ),
)

fun Dish.toEntity(): DishEntity = DishEntity(
    id = id,
    restaurantId = restaurantId,
    name = name,
    calories = nutrients.calories,
    proteins = nutrients.proteins,
    fats = nutrients.fats,
    carbs = nutrients.carbs,
    isActive = true,
)
