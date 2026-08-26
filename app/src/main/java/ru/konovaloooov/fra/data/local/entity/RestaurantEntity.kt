package ru.konovaloooov.fra.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "restaurants")
data class RestaurantEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val cuisine: String,
    @ColumnInfo(defaultValue = "1") val isActive: Boolean = true,
)
