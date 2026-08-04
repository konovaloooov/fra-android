package ru.konovaloooov.fra.domain.usecase
import ru.konovaloooov.fra.domain.model.DailySummary
import ru.konovaloooov.fra.domain.model.Dish
import ru.konovaloooov.fra.domain.model.DishRecommendation
import ru.konovaloooov.fra.domain.model.RecommendationStatus
import javax.inject.Inject

class GetRecommendationsUseCase @Inject constructor() {
    operator fun invoke(
        dishes: List<Dish>,
        dailySummary: DailySummary,
    ): List<DishRecommendation> {
        return dishes
            .map { dish ->
                createRecommendation(
                    dish = dish,
                    dailySummary = dailySummary,
                )
            }
            .sortedByDescending { recommendation ->
                recommendation.score
            }
    }

    private fun createRecommendation(
        dish: Dish,
        dailySummary: DailySummary,
    ): DishRecommendation {
        var score = MAX_SCORE
        val reasons = mutableListOf<String>()
        val nutrients = dish.nutrients
        val remaining = dailySummary.remaining

        if (nutrients.calories > remaining.calories) {
            score -= CALORIES_PENALTY
            reasons += "Превышает остаток калорий"
        }

        if (nutrients.proteins > remaining.proteins) {
            score -= PROTEINS_PENALTY
            reasons += "Превышает остаток белков"
        }

        if (nutrients.fats > remaining.fats) {
            score -= FATS_PENALTY
            reasons += "Превышает остаток жиров"
        }

        if (nutrients.carbs > remaining.carbs) {
            score -= CARBS_PENALTY
            reasons += "Превышает остаток углеводов"
        }

        if (reasons.isEmpty()) {
            reasons += "Укладывается в текущий остаток КБЖУ"
        }

        val finalScore = score.coerceIn(
            minimumValue = MIN_SCORE,
            maximumValue = MAX_SCORE,
        )

        return DishRecommendation(
            dish = dish,
            score = finalScore,
            status = getStatus(finalScore),
            reasons = reasons,
        )
    }

    private fun getStatus(score: Int): RecommendationStatus {
        return when {
            score >= RECOMMENDED_MIN_SCORE ->
                RecommendationStatus.RECOMMENDED

            score >= PARTIALLY_MIN_SCORE ->
                RecommendationStatus.PARTIALLY

            else ->
                RecommendationStatus.NOT_RECOMMENDED
        }
    }

    private companion object {
        const val MIN_SCORE = 0
        const val MAX_SCORE = 100

        const val CALORIES_PENALTY = 50
        const val PROTEINS_PENALTY = 15
        const val FATS_PENALTY = 20
        const val CARBS_PENALTY = 15

        const val RECOMMENDED_MIN_SCORE = 75
        const val PARTIALLY_MIN_SCORE = 45
    }
}