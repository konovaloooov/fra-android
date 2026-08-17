package ru.konovaloooov.fra.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "nutrition_profile")
data class NutritionProfileEntity(
    @PrimaryKey val id: Int = PROFILE_ID,
    val gender: String,
    val age: Int,
    val height: Int,
    val weight: Double,
    val activityLevel: String,
    val goal: String,
    val targetCalories: Double,
    val targetProteins: Double,
    val targetFats: Double,
    val targetCarbs: Double,
) {
    companion object {
        const val PROFILE_ID = 1
    }
}
