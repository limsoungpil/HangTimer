package com.hangtimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.hangtimer.ui.navigation.HangTimerNavGraph
import com.hangtimer.ui.theme.HangTimerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HangTimerTheme {
                val navController = rememberNavController()
                HangTimerNavGraph(navController = navController)
            }
        }
    }
}
