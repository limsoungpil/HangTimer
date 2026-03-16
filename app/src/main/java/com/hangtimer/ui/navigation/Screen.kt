package com.hangtimer.ui.navigation

sealed class Screen(val route: String) {
    data object Main : Screen("main")
    data object PresetEdit : Screen("preset_edit/{presetId}") {
        fun createRoute(presetId: Long = 0L) = "preset_edit/$presetId"
    }
    data object Timer : Screen("timer/{presetId}") {
        fun createRoute(presetId: Long) = "timer/$presetId"
    }
    data object History : Screen("history")
    data object HistoryDetail : Screen("history_detail/{historyId}") {
        fun createRoute(historyId: Long) = "history_detail/$historyId"
    }
}
