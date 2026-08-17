package ru.konovaloooov.fra.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "restaurants")
data class RestaurantEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val cuisine: String,
)
