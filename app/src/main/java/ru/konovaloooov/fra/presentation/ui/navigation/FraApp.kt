package ru.konovaloooov.fra.presentation.ui.navigation
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ru.konovaloooov.fra.presentation.ui.DiaryScreen
import ru.konovaloooov.fra.presentation.ui.HomeScreen
import ru.konovaloooov.fra.presentation.ui.ProfileScreen
import ru.konovaloooov.fra.presentation.ui.RestaurantsScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import ru.konovaloooov.fra.presentation.ui.RecommendationsScreen

@Composable
fun FraApp() {
    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in
            AppDestination.bottomNavigationItems.map { destination ->
                destination.route
            }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AppNavigationBar(
                    currentRoute = currentRoute,
                    onDestinationClick = { destination ->
                        navController.navigate(destination.route) {
                            popUpTo(AppDestination.Home.route) {
                                saveState = true
                            }

                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Home.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(AppDestination.Home.route) {
                HomeScreen()
            }

            composable(AppDestination.Diary.route) {
                DiaryScreen()
            }

            composable(AppDestination.Restaurants.route) {
                RestaurantsScreen(
                    onRestaurantClick = { restaurantId ->
                        navController.navigate(
                            AppDestination.Recommendations.createRoute(
                                restaurantId = restaurantId,
                            )
                        )
                    },
                )
            }

            composable(
                route = AppDestination.Recommendations.route,
                arguments = listOf(
                    navArgument(
                        AppDestination.Recommendations.RESTAURANT_ID_ARGUMENT
                    ) {
                        type = NavType.LongType
                    },
                ),
            ) {
                RecommendationsScreen(
                    onBackClick = navController::navigateUp,
                )
            }

            composable(AppDestination.Profile.route) {
                ProfileScreen()
            }
        }
    }
}
