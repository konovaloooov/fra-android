package ru.konovaloooov.fra.data.local.mapper

import ru.konovaloooov.fra.data.local.entity.DiaryEntryEntity
import ru.konovaloooov.fra.data.local.relation.DiaryEntryWithDish
import ru.konovaloooov.fra.domain.model.DiaryEntry
import ru.konovaloooov.fra.domain.model.MealType

fun DiaryEntryWithDish.toDomain(): DiaryEntry = DiaryEntry(
    id = entry.id,
    dish = dish.toDomain(),
    mealType = MealType.entries.firstOrNull { it.name == entry.mealType } ?: MealType.SNACK,
    portionCount = entry.portionCount,
    consumedAt = entry.consumedAt,
)

fun DiaryEntry.toEntity(): DiaryEntryEntity = DiaryEntryEntity(
    id = 0,
    dishId = dish.id,
    mealType = mealType.name,
    portionCount = portionCount,
    consumedAt = consumedAt,
)
