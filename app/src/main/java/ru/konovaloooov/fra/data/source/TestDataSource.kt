package ru.konovaloooov.fra.data.source
import ru.konovaloooov.fra.domain.model.Dish
import ru.konovaloooov.fra.domain.model.Nutrients
import ru.konovaloooov.fra.domain.model.Restaurant

object TestDataSource {
    val restaurants = listOf(
        Restaurant(
            id = 1,
            name = "Салаты и точка",
            cuisine = "Правильное питание",
        ),
        Restaurant(
            id = 2,
            name = "Шашлычная",
            cuisine = "Гриль",
        ),
        Restaurant(
            id = 3,
            name = "Дада Пицца",
            cuisine = "Итальянская",
        ),
    )

    val dishes = listOf(
        Dish(
            id = 1,
            restaurantId = 1,
            name = "Салат с курицей",
            nutrients = Nutrients(
                calories = 520.0,
                proteins = 42.0,
                fats = 15.0,
                carbs = 48.0,
            ),
        ),
        Dish(
            id = 2,
            restaurantId = 1,
            name = "Салат с тунцом",
            nutrients = Nutrients(
                calories = 610.0,
                proteins = 39.0,
                fats = 28.0,
                carbs = 34.0,
            ),
        ),
        Dish(
            id = 3,
            restaurantId = 2,
            name = "Шашлык куриный",
            nutrients = Nutrients(
                calories = 700.0,
                proteins = 56.0,
                fats = 40.0,
                carbs = 12.0,
            ),
        ),
        Dish(
            id = 4,
            restaurantId = 3,
            name = "Пицца с ветчиной",
            nutrients = Nutrients(
                calories = 840.0,
                proteins = 29.0,
                fats = 37.0,
                carbs = 82.0,
            ),
        ),
    )
}