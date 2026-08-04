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
import ru.konovaloooov.fra.presentation.ui.diary.DiaryScreen
import ru.konovaloooov.fra.presentation.ui.home.HomeScreen
import ru.konovaloooov.fra.presentation.ui.profile.ProfileScreen
import ru.konovaloooov.fra.presentation.ui.restaurants.RestaurantsScreen

@Composable
fun FraApp() {
    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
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
                RestaurantsScreen()
            }

            composable(AppDestination.Profile.route) {
                ProfileScreen()
            }
        }
    }
}