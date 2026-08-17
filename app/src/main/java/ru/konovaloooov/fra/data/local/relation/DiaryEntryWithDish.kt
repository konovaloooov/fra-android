package ru.konovaloooov.fra.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import ru.konovaloooov.fra.data.local.entity.DiaryEntryEntity
import ru.konovaloooov.fra.data.local.entity.DishEntity

data class DiaryEntryWithDish(
    @Embedded val entry: DiaryEntryEntity,
    @Relation(
        parentColumn = "dishId",
        entityColumn = "id",
    )
    val dish: DishEntity,
)
