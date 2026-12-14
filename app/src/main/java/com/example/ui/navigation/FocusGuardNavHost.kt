package com.example.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.VerveBottomNavigation
import com.example.ui.screens.blocks.BlocksScreen
import com.example.ui.screens.chamber.ActiveFocusChamberScreen
import com.example.ui.screens.editor.InterventionEditorScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.insights.InsightsScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.theme.FocusSurface
import com.example.viewmodel.FocusGuardViewModel

// App-level navigation scaffold: bottom nav + NavHost + shared notifications sheet.
@Composable
fun FocusGuardApp(
    viewModel: FocusGuardViewModel = viewModel(factory = FocusGuardViewModel.Factory),
    /** Sends FocusGuard to the background so another app can be brought forward. */
    onMinimise: () -> Unit = {}
) {
    // Controller that drives navigation between composable screens.
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Home.route

    // Local UI state for the notifications bottom sheet.
    var showNotifications by remember { mutableStateOf(false) }

    // Collect ViewModel state as Compose state so UI updates reactively.
    val activeSession by viewModel.activeSession.collectAsState()
    val recentAttempts by viewModel.distractionAttempts.collectAsState()
    val dailyStats by viewModel.dailyStats.collectAsState()
    val isStrictModeEnabled by viewModel.isStrictModeEnabled.collectAsState()

    // Only top-level destinations show the bottom navigation bar.
    val bottomNavRoutes = listOf(
        Screen.Home.route,
        Screen.Blocks.route,
        Screen.Insights.route,
        Screen.Settings.route
    )
    val shouldShowBottomBar = currentRoute in bottomNavRoutes

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = FocusSurface,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (shouldShowBottomBar) {
                    VerveBottomNavigation(
                        currentRoute = currentRoute,
                        onNavigate = { screen ->
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                enterTransition = {
                    fadeIn(tween(220)) + scaleIn(
                        initialScale = 0.985f,
                        animationSpec = tween(220)
                    )
                },
                exitTransition = { fadeOut(tween(160)) },
                popEnterTransition = {
                    fadeIn(tween(220)) + scaleIn(
                        initialScale = 0.985f,
                        animationSpec = tween(220)
                    )
                },
                popExitTransition = { fadeOut(tween(160)) }
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(
                        viewModel = viewModel,
                        onNavigateToChamber = { navController.navigate(Screen.Chamber.route) },
                        onNavigateToBlocks = { navController.navigate(Screen.Blocks.route) },
                        onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                        onNotificationsClick = { showNotifications = true }
                    )
                }

                composable(Screen.Blocks.route) {
                    BlocksScreen(
                        viewModel = viewModel,
                        onNavigateToChamber = { navController.navigate(Screen.Chamber.route) },
                        onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                        onNotificationsClick = { showNotifications = true },
                        onMinimise = onMinimise
                    )
                }

                composable(Screen.Insights.route) {
                    InsightsScreen(
                        viewModel = viewModel,
                        onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                        onNotificationsClick = { showNotifications = true }
                    )
                }

                composable(Screen.Settings.route) {
                    SettingsScreen(
                        viewModel = viewModel,
                        onNavigateToChamber = { navController.navigate(Screen.Chamber.route) },
                        onNavigateToEditor = { navController.navigate(Screen.InterventionEditor.route) },
                        onNotificationsClick = { showNotifications = true }
                    )
                }

                composable(Screen.Chamber.route) {
                    ActiveFocusChamberScreen(
                        viewModel = viewModel,
                        onReturnToFocus = { navController.popBackStack() },
                        onNavigateToEditor = { navController.navigate(Screen.InterventionEditor.route) }
                    )
                }

                composable(Screen.InterventionEditor.route) {
                    InterventionEditorScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onPreviewChamber = { navController.navigate(Screen.Chamber.route) }
                    )
                }
            }
        }

        NotificationsSheet(
            visible = showNotifications,
            onDismissRequest = { showNotifications = false },
            activeSession = activeSession,
            recentAttempts = recentAttempts,
            dailyStats = dailyStats,
            isStrictModeEnabled = isStrictModeEnabled,
            onOpenChamber = {
                showNotifications = false
                navController.navigate(Screen.Chamber.route)
            }
        )
    }
}
