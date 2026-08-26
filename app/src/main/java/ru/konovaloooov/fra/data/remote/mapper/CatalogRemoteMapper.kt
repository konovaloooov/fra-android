package ru.konovaloooov.fra.data.remote.mapper

import ru.konovaloooov.fra.data.local.entity.DishEntity
import ru.konovaloooov.fra.data.local.entity.RestaurantEntity
import ru.konovaloooov.fra.data.remote.dto.DishRemoteDto
import ru.konovaloooov.fra.data.remote.dto.RestaurantRemoteDto

fun RestaurantRemoteDto.toEntity(): RestaurantEntity {
    val entityId = id.toPositiveLong("Restaurant id")
    require(name.isNotBlank()) { "Restaurant $id has a blank name" }
    require(cuisine.isNotBlank()) { "Restaurant $id has a blank cuisine" }

    return RestaurantEntity(
        id = entityId,
        name = name,
        cuisine = cuisine,
        isActive = true,
    )
}

fun DishRemoteDto.toEntity(): DishEntity {
    val entityId = id.toPositiveLong("Dish id")
    require(restaurantId > 0) { "Dish $id has a non-positive restaurantId: $restaurantId" }
    require(name.isNotBlank()) { "Dish $id has a blank name" }
    require(calories.isFinite() && calories >= 0) { "Dish $id has invalid calories: $calories" }
    require(proteins.isFinite() && proteins >= 0) { "Dish $id has invalid proteins: $proteins" }
    require(fats.isFinite() && fats >= 0) { "Dish $id has invalid fats: $fats" }
    require(carbs.isFinite() && carbs >= 0) { "Dish $id has invalid carbs: $carbs" }

    return DishEntity(
        id = entityId,
        restaurantId = restaurantId,
        name = name,
        calories = calories,
        proteins = proteins,
        fats = fats,
        carbs = carbs,
        isActive = true,
    )
}

private fun String.toPositiveLong(fieldName: String): Long {
    val value = toLongOrNull()
        ?: throw IllegalArgumentException("$fieldName must be a numeric string: $this")
    require(value > 0) { "$fieldName must be positive: $this" }
    return value
}
