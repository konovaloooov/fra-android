package ru.konovaloooov.fra.domain.usecase
import ru.konovaloooov.fra.domain.model.DailySummary
import ru.konovaloooov.fra.domain.model.DiaryEntry
import ru.konovaloooov.fra.domain.model.Nutrients
import javax.inject.Inject

class CalculateDailySummaryUseCase @Inject constructor() {
    operator fun invoke(
        target: Nutrients,
        entries: List<DiaryEntry>,
    ): DailySummary {
        val consumed = entries.fold(emptyNutrients()) { total, entry ->
            add(
                first = total,
                second = multiplyByPortions(
                    nutrients = entry.dish.nutrients,
                    portionCount = entry.portionCount,
                ),
            )
        }

        return DailySummary(
            target = target,
            consumed = consumed,
            remaining = calculateRemaining(
                target = target,
                consumed = consumed,
            ),
        )
    }

    private fun emptyNutrients(): Nutrients {
        return Nutrients(
            calories = 0.0,
            proteins = 0.0,
            fats = 0.0,
            carbs = 0.0,
        )
    }

    private fun multiplyByPortions(
        nutrients: Nutrients,
        portionCount: Int,
    ): Nutrients {
        require(portionCount > 0) {
            "Количество порций должно быть больше 0"
        }

        return Nutrients(
            calories = nutrients.calories * portionCount,
            proteins = nutrients.proteins * portionCount,
            fats = nutrients.fats * portionCount,
            carbs = nutrients.carbs * portionCount,
        )
    }

    private fun add(
        first: Nutrients,
        second: Nutrients,
    ): Nutrients {
        return Nutrients(
            calories = first.calories + second.calories,
            proteins = first.proteins + second.proteins,
            fats = first.fats + second.fats,
            carbs = first.carbs + second.carbs,
        )
    }

    private fun calculateRemaining(
        target: Nutrients,
        consumed: Nutrients,
    ): Nutrients {
        return Nutrients(
            calories = (target.calories - consumed.calories)
                .coerceAtLeast(0.0),
            proteins = (target.proteins - consumed.proteins)
                .coerceAtLeast(0.0),
            fats = (target.fats - consumed.fats)
                .coerceAtLeast(0.0),
            carbs = (target.carbs - consumed.carbs)
                .coerceAtLeast(0.0),
        )
    }
}