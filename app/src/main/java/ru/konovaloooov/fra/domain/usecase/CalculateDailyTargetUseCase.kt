package ru.konovaloooov.fra.domain.usecase

import ru.konovaloooov.fra.domain.model.ActivityLevel
import ru.konovaloooov.fra.domain.model.Gender
import ru.konovaloooov.fra.domain.model.Nutrients
import ru.konovaloooov.fra.domain.model.NutritionGoal
import javax.inject.Inject
import kotlin.math.round

class CalculateDailyTargetUseCase @Inject constructor() {
    operator fun invoke(
        gender: Gender,
        age: Int,
        height: Int,
        weight: Double,
        activityLevel: ActivityLevel,
        goal: NutritionGoal,
    ): Nutrients {
        val basalCalories = 10 * weight + 6.25 * height - 5 * age + when (gender) {
            Gender.MALE -> 5
            Gender.FEMALE -> -161
        }
        val activityMultiplier = when (activityLevel) {
            ActivityLevel.LOW -> 1.2
            ActivityLevel.MEDIUM -> 1.55
            ActivityLevel.HIGH -> 1.725
        }
        val goalAdjustment = when (goal) {
            NutritionGoal.LOSE_WEIGHT -> -300.0
            NutritionGoal.MAINTAIN_WEIGHT -> 0.0
            NutritionGoal.GAIN_WEIGHT -> 300.0
        }
        val calories = (basalCalories * activityMultiplier + goalAdjustment).coerceAtLeast(1_200.0)
        val proteins = weight * 1.6
        val fats = weight * 0.8
        val carbs = ((calories - proteins * 4 - fats * 9) / 4).coerceAtLeast(0.0)

        return Nutrients(
            calories = calories.roundToOneDecimal(),
            proteins = proteins.roundToOneDecimal(),
            fats = fats.roundToOneDecimal(),
            carbs = carbs.roundToOneDecimal(),
        )
    }

    private fun Double.roundToOneDecimal(): Double = round(this * 10) / 10
}
