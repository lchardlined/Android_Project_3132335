package com.example.md_project_3132335_vsevolod_yushchuk.navigation


//Vsevolod Yushchuk
//3132335
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.md_project_3132335_vsevolod_yushchuk.screens.GameScreen
import com.example.md_project_3132335_vsevolod_yushchuk.screens.MainMenuScreen
import com.example.md_project_3132335_vsevolod_yushchuk.screens.ProfileScreen

@Composable
fun NavGraph() {

    val navController: NavHostController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.MainMenu.route
    ) {


        composable("main_menu") {

            MainMenuScreen(
                navController = navController
            )

        }

        composable("profile") {

            ProfileScreen(
                navController = navController
            )

        }

        composable("game") {

            GameScreen(
                navController = navController
            )

        }

    }

}