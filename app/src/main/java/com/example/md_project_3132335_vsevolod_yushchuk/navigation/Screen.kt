package com.example.md_project_3132335_vsevolod_yushchuk.navigation
sealed class Screen(val route: String) {
    object MainMenu : Screen("main_menu")
    object Profile : Screen("profile")
    object Game : Screen("game")
}