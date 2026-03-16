package com.hangtimer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.hangtimer.ui.screen.HistoryDetailScreen
import com.hangtimer.ui.screen.HistoryScreen
import com.hangtimer.ui.screen.MainScreen
import com.hangtimer.ui.screen.PresetEditScreen
import com.hangtimer.ui.screen.TimerScreen

@Composable
fun HangTimerNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        composable(route = Screen.Main.route) {
            MainScreen(
                onNavigateToPresetEdit = { presetId ->
                    navController.navigate(Screen.PresetEdit.createRoute(presetId))
                },
                onNavigateToTimer = { presetId ->
                    navController.navigate(Screen.Timer.createRoute(presetId))
                },
                onNavigateToHistory = {
                    navController.navigate(Screen.History.route)
                }
            )
        }

        composable(
            route = "preset_edit/{presetId}",
            arguments = listOf(
                navArgument("presetId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { backStackEntry ->
            val presetId = backStackEntry.arguments?.getLong("presetId") ?: 0L
            PresetEditScreen(
                presetId = presetId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "timer/{presetId}",
            arguments = listOf(
                navArgument("presetId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val presetId = backStackEntry.arguments?.getLong("presetId") ?: 0L
            TimerScreen(
                presetId = presetId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = Screen.History.route) {
            HistoryScreen(
                onNavigateToDetail = { historyId ->
                    navController.navigate(Screen.HistoryDetail.createRoute(historyId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "history_detail/{historyId}",
            arguments = listOf(
                navArgument("historyId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val historyId = backStackEntry.arguments?.getLong("historyId") ?: 0L
            HistoryDetailScreen(
                historyId = historyId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
