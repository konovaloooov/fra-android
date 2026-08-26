package ru.konovaloooov.fra.presentation.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.konovaloooov.fra.presentation.components.LoadingState
import ru.konovaloooov.fra.presentation.model.AuthUiEvent
import ru.konovaloooov.fra.presentation.model.AuthUiState
import ru.konovaloooov.fra.presentation.ui.DiaryScreen
import ru.konovaloooov.fra.presentation.ui.HomeScreen
import ru.konovaloooov.fra.presentation.ui.LoginScreen
import ru.konovaloooov.fra.presentation.ui.ProfileScreen
import ru.konovaloooov.fra.presentation.ui.RecommendationsScreen
import ru.konovaloooov.fra.presentation.ui.RegisterScreen
import ru.konovaloooov.fra.presentation.ui.RestaurantsScreen
import ru.konovaloooov.fra.presentation.viewmodel.AuthViewModel

@Composable
fun FraApp(viewModel: AuthViewModel = hiltViewModel()) {
    val authState by viewModel.uiState.collectAsStateWithLifecycle()

    when (authState) {
        AuthUiState.Loading -> LoadingState()
        AuthUiState.Unauthenticated -> AuthNavigation(viewModel)
        is AuthUiState.Authenticated -> MainNavigation()
    }
}

@Composable
private fun AuthNavigation(viewModel: AuthViewModel) {
    val navController = rememberNavController()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is AuthUiEvent.Error -> snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AuthDestination.Login.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(AuthDestination.Login.route) {
                LoginScreen(
                    state = formState,
                    onEmailChanged = viewModel::onEmailChanged,
                    onPasswordChanged = viewModel::onPasswordChanged,
                    onSignIn = viewModel::signIn,
                    onRegisterClick = {
                        navController.navigate(AuthDestination.Register.route)
                    },
                )
            }
            composable(AuthDestination.Register.route) {
                RegisterScreen(
                    state = formState,
                    onEmailChanged = viewModel::onEmailChanged,
                    onPasswordChanged = viewModel::onPasswordChanged,
                    onConfirmPasswordChanged = viewModel::onConfirmPasswordChanged,
                    onRegister = viewModel::register,
                    onSignInClick = navController::navigateUp,
                )
            }
        }
    }
}

@Composable
private fun MainNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in AppDestination.bottomNavigationItems.map { it.route }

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
                            AppDestination.Recommendations.createRoute(restaurantId)
                        )
                    },
                )
            }
            composable(
                route = AppDestination.Recommendations.route,
                arguments = listOf(
                    navArgument(AppDestination.Recommendations.RESTAURANT_ID_ARGUMENT) {
                        type = NavType.LongType
                    },
                ),
            ) {
                RecommendationsScreen(onBackClick = navController::navigateUp)
            }
            composable(AppDestination.Profile.route) {
                ProfileScreen()
            }
        }
    }
}
