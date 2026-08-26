package ru.konovaloooov.fra.data.local.mapper

import ru.konovaloooov.fra.data.local.entity.RestaurantEntity
import ru.konovaloooov.fra.domain.model.Restaurant

fun RestaurantEntity.toDomain(): Restaurant = Restaurant(
    id = id,
    name = name,
    cuisine = cuisine,
)

fun Restaurant.toEntity(): RestaurantEntity = RestaurantEntity(
    id = id,
    name = name,
    cuisine = cuisine,
    isActive = true,
)
