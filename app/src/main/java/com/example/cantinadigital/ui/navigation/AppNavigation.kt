package com.example.cantinadigital.ui.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cantinadigital.data.remote.FirebaseProvider
import com.example.cantinadigital.ui.features.login.LoginScreen
import com.example.cantinadigital.ui.features.signup.SignUpScreen
import com.example.cantinadigital.ui.mainScreen.MainScreen
import com.example.cantinadigital.ui.theme.CantinaDigitalTheme
import com.example.cantinadigital.ui.theme.ThemeViewModel

sealed class Screen(
    val route: String
) {
    object SignUp : Screen("signup")
    object Login : Screen("login")
    object Main : Screen("main")
}

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val themeViewModel: ThemeViewModel = hiltViewModel()

    val themeMode = themeViewModel.themeMode
        .collectAsStateWithLifecycle()
        .value

    var startDestination by remember { mutableStateOf(Screen.SignUp.route) }
    var isCheckingSection by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        // Verifica se há um usuário logado no Firebase Auth
        val currentUser = FirebaseProvider.auth.currentUser
        startDestination = if (currentUser != null) Screen.Main.route else Screen.SignUp.route
        isCheckingSection = false
    }

    if (isCheckingSection) return

    CantinaDigitalTheme(themeMode = themeMode) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = {
                slideInHorizontally(initialOffsetX = { it })
            },
            exitTransition = {
                slideOutHorizontally(targetOffsetX = { -it })
            },
            popEnterTransition = {
                slideInHorizontally(initialOffsetX = { -it })
            },
            popExitTransition = {
                slideOutHorizontally(targetOffsetX = { it })
            }
        ) {
            composable(Screen.SignUp.route) {
                SignUpScreen(
                    viewModel = hiltViewModel(),
                    onSignUpSuccess = {
                        navController.navigate(Screen.Main.route) {
                            popUpTo(Screen.SignUp.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.SignUp.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = hiltViewModel(),
                    onLoginSuccess = {
                        navController.navigate(Screen.Main.route) {
                            popUpTo(Screen.Login.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                    onNavigateToSignUp = {
                        navController.navigate(Screen.SignUp.route) {
                            popUpTo(Screen.Login.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Screen.Main.route) {
                MainScreen(
                    themeMode = themeMode,
                    onThemeModeChange = themeViewModel::setThemeMode,
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}