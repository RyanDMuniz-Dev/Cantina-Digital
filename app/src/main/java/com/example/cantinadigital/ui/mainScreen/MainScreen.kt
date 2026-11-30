
package com.example.cantinadigital.ui.mainScreen

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cantinadigital.data.model.ThemeMode
import com.example.cantinadigital.ui.components.appbar.CantinaBottomBar
import com.example.cantinadigital.ui.components.appbar.CantinaTopBar
import com.example.cantinadigital.ui.components.appbar.NavigationItem
import com.example.cantinadigital.ui.features.dashboard.DashboardScreen
import com.example.cantinadigital.ui.features.insights.InsightsScreen
import com.example.cantinadigital.ui.features.logs.LogsScreen
import com.example.cantinadigital.ui.features.orders.OrdersScreen
import com.example.cantinadigital.ui.features.settings.SettingsScreen
import com.example.cantinadigital.ui.features.stock.StockScreen

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLogout: () -> Unit
) {

    val navController = rememberNavController()

    val currentBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry.value?.destination?.route

    val currentItem = NavigationItem.items.find {
        it.route == currentRoute
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            CantinaTopBar(
                modifier = Modifier,
                onNotificationClick = {
                    if (currentRoute != NavigationItem.Logs.route) {
                        navController.navigate(NavigationItem.Logs.route) {
                            launchSingleTop = true
                        }
                    }
                },
                onProfileClick = {
                    if (currentRoute != NavigationItem.Settings.route) {
                        navController.navigate(NavigationItem.Settings.route) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        },
        bottomBar = {
            AnimatedVisibility (
                visible = currentRoute in setOf(
                    NavigationItem.Dashboard.route,
                    NavigationItem.Orders.route,
                    NavigationItem.Stock.route,
                    NavigationItem.Insights.route
                ),
                enter = slideInVertically(
                    animationSpec = tween(250)
                ) { height -> height } + fadeIn(
                    animationSpec = tween(180)
                ),
                exit = slideOutVertically(
                    animationSpec = tween(250)
                ) { height -> height } + fadeOut(
                    animationSpec = tween(180)
                )
            ) {
                if (currentItem != null) {
                    CantinaBottomBar(
                        modifier = Modifier,
                        selected = currentItem,
                        onSelected = { item ->
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            modifier = Modifier.padding(innerPadding),
            navController = navController,
            startDestination = NavigationItem.Dashboard.route,
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                ) + fadeIn(animationSpec = tween(300))
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                ) + fadeOut(animationSpec = tween(300))
            },
            popEnterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300)
                ) + fadeIn(animationSpec = tween(300))
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300)
                ) + fadeOut(animationSpec = tween(300))
            }
        ) {

            composable(NavigationItem.Dashboard.route) {
                DashboardScreen()
            }

            composable(NavigationItem.Orders.route) {
                OrdersScreen()
            }

            composable(NavigationItem.Stock.route) {
                StockScreen()
            }

            composable(NavigationItem.Insights.route) {
                InsightsScreen()
            }

            composable(NavigationItem.Settings.route) {
                SettingsScreen(
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    onLogout = onLogout,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(NavigationItem.Logs.route) {
                LogsScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
