package com.example.md_project_3132335_vsevolod_yushchuk

// Vsevolod Yushchuk
// 3132335

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.md_project_3132335_vsevolod_yushchuk.navigation.NavGraph
import com.example.md_project_3132335_vsevolod_yushchuk.ui.theme.VisualNovelTheme
import com.example.md_project_3132335_vsevolod_yushchuk.music.MusicManager

class MainActivity : ComponentActivity() {

    override fun onDestroy() {
        MusicManager.release()
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Hide status bar and navigation bar
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        MusicManager.start(
            this,
            "main_menu_music"
        )



        setContent {
            VisualNovelTheme {
                NavGraph()
            }
        }
    }
}