package com.example.md_project_3132335_vsevolod_yushchuk


//Vsevolod Yushchuk
//3132335
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.md_project_3132335_vsevolod_yushchuk.navigation.NavGraph
import com.example.md_project_3132335_vsevolod_yushchuk.ui.theme.VisualNovelTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            VisualNovelTheme {
                NavGraph()
            }
        }
    }
}