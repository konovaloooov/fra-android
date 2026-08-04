package ru.konovaloooov.fra.presentation.ui.navigation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector

sealed class AppDestination(
    val route: String,
    val title: String,
    val icon: ImageVector,
) {
    data object Home : AppDestination(
        route = "home",
        title = "Главная",
        icon = Icons.Default.Home,
    )

    data object Diary : AppDestination(
        route = "diary",
        title = "Дневник",
        icon = Icons.Default.List,
    )

    data object Restaurants : AppDestination(
        route = "restaurants",
        title = "Рестораны",
        icon = Icons.Default.Restaurant,
    )

    data object Profile : AppDestination(
        route = "profile",
        title = "Профиль",
        icon = Icons.Default.Person,
    )

    data object Recommendations : AppDestination(
        route = "recommendations/{restaurantId}",
        title = "Рекомендации",
        icon = Icons.Default.Restaurant,
    ) {
        const val RESTAURANT_ID_ARGUMENT = "restaurantId"

        fun createRoute(restaurantId: Long): String {
            return "recommendations/$restaurantId"
        }
    }

    companion object {
        val bottomNavigationItems = listOf(
            Home,
            Diary,
            Restaurants,
            Profile,
        )
    }
}