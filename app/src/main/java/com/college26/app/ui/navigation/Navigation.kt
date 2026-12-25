package com.college26.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.college26.app.di.AppContainer

/**
 * Целевые экраны навигации (строковые маршруты, без лишней зависимости kotlinx.serialization).
 */
object Screens {
    const val Home = "home"
    const val Schedule = "schedule"
    const val Settings = "settings"
    const val About = "about"
}

/**
 * Главный граф навигации приложения.
 */
@Composable
fun CollegeNavGraph(container: AppContainer, navController: androidx.navigation.NavController) {
    NavHost(navController = navController, startDestination = Screens.Home) {
        composable(route = Screens.Home) {
            HomeScreen(container, navController)
        }
        composable(route = Screens.Schedule) {
            ScheduleScreen(container, navController)
        }
        composable(route = Screens.Settings) {
            SettingsScreen(container, navController)
        }
        composable(route = Screens.About) {
            AboutScreen(navController)
        }
    }
}
