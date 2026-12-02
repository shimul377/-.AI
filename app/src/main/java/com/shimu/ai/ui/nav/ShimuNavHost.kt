package com.shimu.ai.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shimu.ai.ui.screens.ApiSettingsScreen
import com.shimu.ai.ui.screens.ChatScreen
import com.shimu.ai.ui.screens.HomeScreen
import com.shimu.ai.ui.screens.PlaceholderScreen
import com.shimu.ai.ui.screens.SplashScreen

@Composable
fun ShimuNavHost() {
    val nav = rememberNavController()
    val inner = Screen.values().filter { it != Screen.Splash && it != Screen.Home }
    NavHost(nav, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen {
                nav.navigate(Screen.Home.route) { popUpTo(Screen.Splash.route) { inclusive = true } }
            }
        }
        composable(Screen.Home.route) { HomeScreen(inner) { nav.navigate(it.route) } }
        composable(Screen.Chat.route) { ChatScreen() }
        composable(Screen.ApiSettings.route) { ApiSettingsScreen() }
        inner.filter { it != Screen.Chat && it != Screen.ApiSettings }.forEach { s ->
            composable(s.route) { PlaceholderScreen(s.title) { nav.popBackStack() } }
        }
    }
}
